import { CurrencyPipe } from '@angular/common';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { FinanceApiService, getApiErrorMessage } from '../../core/services/finance-api.service';
import { Operation } from '../../core/models/operation.model';
import { sumAmounts } from '../../core/utils/money';
import { TransactionTableComponent } from '../../shared/components/transaction-table.component';

interface MonthlyFlow {
  label: string;
  income: number;
  expenses: number;
  incomeHeight: number;
  expenseHeight: number;
}

@Component({
  selector: 'app-dashboard-page',
  imports: [CurrencyPipe, RouterLink, TransactionTableComponent],
  templateUrl: './dashboard-page.component.html',
  styleUrl: './dashboard-page.component.scss',
})
export class DashboardPageComponent implements OnInit {
  private readonly financeApi = inject(FinanceApiService);

  protected readonly operations = signal<Operation[]>([]);
  protected readonly currentMonthOperations = computed(() => {
    const now = new Date();
    const month = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`;
    return this.operations().filter((operation) => operation.date.startsWith(month));
  });
  protected readonly loading = signal(true);
  protected readonly error = signal('');
  protected readonly totalIncome = computed(() => this.sumByType('REVENU', this.currentMonthOperations()));
  protected readonly totalExpenses = computed(() => this.sumByType('DEPENSE', this.currentMonthOperations()));
  protected readonly incomeCount = computed(
    () => this.currentMonthOperations().filter((operation) => operation.type === 'REVENU').length,
  );
  protected readonly expenseCount = computed(
    () => this.currentMonthOperations().filter((operation) => operation.type === 'DEPENSE').length,
  );
  protected readonly balance = computed(() => this.totalIncome() - this.totalExpenses());
  protected readonly monthlyFlow = computed(() => this.buildMonthlyFlow(this.operations()));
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

    this.financeApi.getOperations().subscribe({
      next: (operations) => {
        this.operations.set(operations);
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

  private sumByType(type: Operation['type'], operations: Operation[]): number {
    return sumAmounts(
      operations.filter((operation) => operation.type === type).map((operation) => operation.montant),
    );
  }

  private buildMonthlyFlow(operations: Operation[]): MonthlyFlow[] {
    const now = new Date();
    const months = Array.from({ length: 6 }, (_, index) => {
      const monthDate = new Date(now.getFullYear(), now.getMonth() - 5 + index, 1);
      const key = `${monthDate.getFullYear()}-${String(monthDate.getMonth() + 1).padStart(2, '0')}`;
      const monthOperations = operations.filter((operation) => operation.date.startsWith(key));
      return {
        label: new Intl.DateTimeFormat('fr-TN', { month: 'short' })
          .format(monthDate)
          .replace('.', ''),
        income: sumAmounts(
          monthOperations.filter((operation) => operation.type === 'REVENU').map((operation) => operation.montant),
        ),
        expenses: sumAmounts(
          monthOperations.filter((operation) => operation.type === 'DEPENSE').map((operation) => operation.montant),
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
}
