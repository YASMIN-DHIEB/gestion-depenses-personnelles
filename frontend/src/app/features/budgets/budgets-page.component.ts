import { CurrencyPipe } from '@angular/common';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { Budget } from '../../core/models/budget.model';
import { ExpenseCategory } from '../../core/models/category.model';
import { Operation } from '../../core/models/operation.model';
import { FinanceApiService, getApiErrorMessage } from '../../core/services/finance-api.service';
import { sumAmounts } from '../../core/utils/money';

interface BudgetRow extends Budget {
  spent: number;
  progress: number;
}

@Component({
  selector: 'app-budgets-page',
  imports: [CurrencyPipe, ReactiveFormsModule],
  templateUrl: './budgets-page.component.html',
  styleUrl: './budgets-page.component.scss',
})
export class BudgetsPageComponent implements OnInit {
  private readonly api = inject(FinanceApiService);
  private readonly formBuilder = inject(FormBuilder);
  protected readonly selectedMonth = signal(this.currentMonth());
  protected readonly budgets = signal<Budget[]>([]);
  protected readonly categories = signal<ExpenseCategory[]>([]);
  private readonly expenses = signal<Operation[]>([]);
  protected readonly loading = signal(true);
  protected readonly submitting = signal(false);
  protected readonly error = signal('');
  protected readonly success = signal('');
  protected readonly editing = signal<Budget | null>(null);
  protected readonly rows = computed<BudgetRow[]>(() =>
    this.budgets().map((budget) => {
      const monthExpenses = this.expenses().filter((operation) =>
        operation.date.startsWith(this.selectedMonth()),
      );
      const relevantExpenses =
        budget.categorieId === null
          ? monthExpenses
          : monthExpenses.filter((operation) => operation.categorieId === budget.categorieId);
      const spent = sumAmounts(relevantExpenses.map((operation) => operation.montant));
      return {
        ...budget,
        spent,
        progress:
          budget.montantLimite === 0
            ? 0
            : Math.min(Math.round((spent / budget.montantLimite) * 100), 100),
      };
    }),
  );
  protected readonly form = this.formBuilder.group({
    montantLimite: [
      null as number | null,
      [Validators.required, Validators.min(0.001), Validators.pattern(/^\d+(\.\d{1,3})?$/)],
    ],
    categorieId: [null as number | null],
  });

  ngOnInit(): void {
    this.loadData();
  }

  protected changeMonth(month: string): void {
    if (!/^\d{4}-\d{2}$/.test(month)) return;
    this.selectedMonth.set(month);
    this.cancelEdit();
    this.loadData();
  }

  protected loadData(): void {
    const [annee, mois] = this.selectedMonth().split('-').map(Number);
    this.loading.set(true);
    this.error.set('');
    forkJoin({
      budgets: this.api.getBudgets(annee, mois),
      categories: this.api.getCategories(),
      expenses: this.api.getExpenses(),
    }).subscribe({
      next: ({ budgets, categories, expenses }) => {
        this.budgets.set(budgets);
        this.categories.set(categories);
        this.expenses.set(expenses);
        this.loading.set(false);
      },
      error: (error: unknown) => {
        this.error.set(getApiErrorMessage(error, 'Les budgets n’ont pas pu être chargés.'));
        this.loading.set(false);
      },
    });
  }

  protected save(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid) return;
    const montantLimite = this.form.controls.montantLimite.value;
    if (montantLimite === null) return;
    const [annee, mois] = this.selectedMonth().split('-').map(Number);
    const request = {
      annee,
      mois,
      montantLimite,
      categorieId: this.form.controls.categorieId.value ?? null,
    };
    const editing = this.editing();
    this.submitting.set(true);
    this.error.set('');
    const saveRequest = editing
      ? this.api.updateBudget(editing.id, request)
      : this.api.createBudget(request);
    saveRequest.subscribe({
      next: (budget) => {
        this.submitting.set(false);
        this.budgets.update((items) =>
          editing
            ? items.map((item) => (item.id === budget.id ? budget : item))
            : [...items, budget],
        );
        this.success.set(editing ? 'Budget modifié.' : 'Budget créé.');
        this.cancelEdit();
      },
      error: (error: unknown) => {
        this.submitting.set(false);
        this.error.set(getApiErrorMessage(error, 'Le budget n’a pas pu être enregistré.'));
      },
    });
  }

  protected editBudget(budget: Budget): void {
    this.editing.set(budget);
    this.form.setValue({ montantLimite: budget.montantLimite, categorieId: budget.categorieId });
    this.success.set('');
    this.error.set('');
  }

  protected cancelEdit(): void {
    this.editing.set(null);
    this.form.reset({ montantLimite: null, categorieId: null });
  }

  protected deleteBudget(budget: Budget): void {
    if (!window.confirm('Supprimer ce budget ?')) return;
    this.api.deleteBudget(budget.id).subscribe({
      next: () => {
        this.budgets.update((items) => items.filter((item) => item.id !== budget.id));
        this.success.set('Budget supprimé.');
      },
      error: (error: unknown) =>
        this.error.set(getApiErrorMessage(error, 'Le budget n’a pas pu être supprimé.')),
    });
  }

  private currentMonth(): string {
    const date = new Date();
    return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}`;
  }
}
