import { CurrencyPipe } from '@angular/common';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import type { Budget } from '../../core/models/budget.model';
import type { ExpenseCategory } from '../../core/models/category.model';
import { FinanceApiService, getApiErrorMessage } from '../../core/services/finance-api.service';
import type { Operation } from '../../core/models/operation.model';
import { sumAmounts } from '../../core/utils/money';
import { TransactionTableComponent } from '../../shared/components/transaction-table.component';
import {
  buildBudgetHistory,
  getLastSixMonths,
  summarizeCategoryExpenses,
} from './dashboard-analytics.mjs';
import type { CategoryExpenseSummary } from './dashboard-analytics.mjs';

interface MonthlyFlow {
  label: string;
  income: number;
  expenses: number;
  incomeHeight: number;
  expenseHeight: number;
}

interface ColoredCategorySummary extends CategoryExpenseSummary {
  color: string;
}

interface BudgetScope {
  key: string;
  label: string;
}

const CATEGORY_COLORS = [
  '#4d9b70',
  '#e8aa82',
  '#7185bd',
  '#d47768',
  '#8f79ad',
  '#d1a947',
  '#579aa1',
  '#9caa78',
];

@Component({
  selector: 'app-dashboard-page',
  imports: [CurrencyPipe, RouterLink, TransactionTableComponent],
  templateUrl: './dashboard-page.component.html',
  styleUrl: './dashboard-page.component.scss',
})
export class DashboardPageComponent implements OnInit {
  private readonly financeApi = inject(FinanceApiService);

  protected readonly operations = signal<Operation[]>([]);
  protected readonly categories = signal<ExpenseCategory[]>([]);
  protected readonly budgets = signal<Budget[]>([]);
  protected readonly budgetMonths = signal(getLastSixMonths());
  protected readonly selectedCategoryMonth = signal(this.currentMonth());
  protected readonly selectedBudgetScope = signal('general');
  protected readonly currentMonthOperations = computed(() => {
    const now = new Date();
    const month = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`;
    return this.operations().filter((operation) => operation.date.startsWith(month));
  });
  protected readonly loading = signal(true);
  protected readonly error = signal('');
  protected readonly totalIncome = computed(() =>
    this.sumByType('REVENU', this.currentMonthOperations()),
  );
  protected readonly totalExpenses = computed(() =>
    this.sumByType('DEPENSE', this.currentMonthOperations()),
  );
  protected readonly incomeCount = computed(
    () => this.currentMonthOperations().filter((operation) => operation.type === 'REVENU').length,
  );
  protected readonly expenseCount = computed(
    () => this.currentMonthOperations().filter((operation) => operation.type === 'DEPENSE').length,
  );
  protected readonly balance = computed(() => this.totalIncome() - this.totalExpenses());
  protected readonly monthlyFlow = computed(() => this.buildMonthlyFlow(this.operations()));
  protected readonly categorySlices = computed<ColoredCategorySummary[]>(() =>
    summarizeCategoryExpenses(
      this.operations(),
      this.categories(),
      this.selectedCategoryMonth(),
    ).map((category, index) => ({
      ...category,
      color: CATEGORY_COLORS[index % CATEGORY_COLORS.length],
    })),
  );
  protected readonly categoryTotal = computed(() =>
    sumAmounts(this.categorySlices().map((category) => category.amount)),
  );
  protected readonly categoryGradient = computed(() => {
    const total = this.categoryTotal();
    if (total === 0) return 'conic-gradient(#edf2ee 0% 100%)';

    let position = 0;
    const stops = this.categorySlices()
      .filter((category) => category.amount > 0)
      .map((category) => {
        const end = position + (category.amount / total) * 100;
        const stop = `${category.color} ${position}% ${end}%`;
        position = end;
        return stop;
      });
    return `conic-gradient(${stops.join(', ')})`;
  });
  protected readonly budgetScopes = computed<BudgetScope[]>(() => {
    const categoryNames = new Map(
      this.categories().map((category) => [category.idCategorie, category.nom]),
    );
    const categoryScopes = new Map<number, string>();
    for (const budget of this.budgets()) {
      if (budget.categorieId !== null) {
        categoryScopes.set(
          budget.categorieId,
          budget.categorieNom || categoryNames.get(budget.categorieId) || 'Catégorie',
        );
      }
    }
    return [
      { key: 'general', label: 'Toutes les dépenses' },
      ...[...categoryScopes.entries()]
        .sort((left, right) => left[1].localeCompare(right[1], 'fr'))
        .map(([id, label]) => ({ key: `category-${id}`, label })),
    ];
  });
  protected readonly budgetHistory = computed(() => {
    const history = buildBudgetHistory(
      this.budgetMonths(),
      this.budgets(),
      this.operations(),
      this.selectedBudgetScope(),
    );
    const maximum = Math.max(1, ...history.flatMap((month) => [month.budget ?? 0, month.spent]));
    return history.map((month) => ({
      ...month,
      budgetWidth: month.budget === null ? 0 : (month.budget / maximum) * 100,
      spentWidth: (month.spent / maximum) * 100,
    }));
  });
  protected readonly hasBudgetHistory = computed(() =>
    this.budgetHistory().some((month) => month.budget !== null || month.spent > 0),
  );
  protected readonly recentOperations = computed(() => this.operations().slice(0, 5));
  protected readonly expenseRatio = computed(() => {
    const income = this.totalIncome();
    return income === 0 ? 0 : Math.min(Math.round((this.totalExpenses() / income) * 100), 100);
  });

  ngOnInit(): void {
    this.loadOperations();
  }

  protected loadOperations(): void {
    this.loading.set(true);
    this.error.set('');

    forkJoin({
      operations: this.financeApi.getOperations(),
      categories: this.financeApi.getCategories(),
      budgets: forkJoin(
        this.budgetMonths().map((month) => this.financeApi.getBudgets(month.year, month.month)),
      ),
    }).subscribe({
      next: ({ operations, categories, budgets }) => {
        this.operations.set(operations);
        this.categories.set(categories);
        this.budgets.set(budgets.flat());
        const generalBudgetExists = budgets.flat().some((budget) => budget.categorieId === null);
        const firstCategoryBudget = budgets.flat().find((budget) => budget.categorieId !== null);
        if (
          !generalBudgetExists &&
          firstCategoryBudget &&
          firstCategoryBudget.categorieId !== null
        ) {
          this.selectedBudgetScope.set(`category-${firstCategoryBudget.categorieId}`);
        } else {
          this.selectedBudgetScope.set('general');
        }
        this.loading.set(false);
      },
      error: (error: unknown) => {
        this.error.set(
          getApiErrorMessage(error, 'Les données financières n’ont pas pu être chargées.'),
        );
        this.loading.set(false);
      },
    });
  }

  protected setCategoryMonth(month: string): void {
    if (/^\d{4}-(0[1-9]|1[0-2])$/.test(month)) {
      this.selectedCategoryMonth.set(month);
    }
  }

  protected setBudgetScope(scope: string): void {
    if (this.budgetScopes().some((option) => option.key === scope)) {
      this.selectedBudgetScope.set(scope);
    }
  }

  private sumByType(type: Operation['type'], operations: Operation[]): number {
    return sumAmounts(
      operations
        .filter((operation) => operation.type === type)
        .map((operation) => operation.montant),
    );
  }

  private buildMonthlyFlow(operations: Operation[]): MonthlyFlow[] {
    const months = getLastSixMonths().map(({ key, label }) => {
      const monthOperations = operations.filter((operation) => operation.date.startsWith(key));
      return {
        label,
        income: sumAmounts(
          monthOperations
            .filter((operation) => operation.type === 'REVENU')
            .map((operation) => operation.montant),
        ),
        expenses: sumAmounts(
          monthOperations
            .filter((operation) => operation.type === 'DEPENSE')
            .map((operation) => operation.montant),
        ),
      };
    });
    const highestValue = Math.max(1, ...months.flatMap((month) => [month.income, month.expenses]));

    return months.map((month) => ({
      ...month,
      incomeHeight: Math.max((month.income / highestValue) * 100, month.income ? 4 : 0),
      expenseHeight: Math.max((month.expenses / highestValue) * 100, month.expenses ? 4 : 0),
    }));
  }

  private currentMonth(): string {
    const date = new Date();
    return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}`;
  }
}
