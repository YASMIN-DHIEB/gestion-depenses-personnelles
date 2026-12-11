import { CurrencyPipe } from '@angular/common';
import { Component, computed, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { forkJoin } from 'rxjs';
import { ExpenseCategory } from '../../core/models/category.model';
import { Operation, OperationRequest, OperationType } from '../../core/models/operation.model';
import { MonthlyReport } from '../../core/models/report.model';
import { sumAmounts } from '../../core/utils/money';
import { FinanceApiService, getApiErrorMessage } from '../../core/services/finance-api.service';
import { TransactionTableComponent } from '../../shared/components/transaction-table.component';
import { createOperationForm } from './operation-form.mjs';
import { buildMonthlyCsv, filterOperations } from './transaction-report.mjs';

type OperationFilter = 'TOUTES' | OperationType;

@Component({
  selector: 'app-transactions-page',
  imports: [CurrencyPipe, ReactiveFormsModule, TransactionTableComponent],
  templateUrl: './transactions-page.component.html',
  styleUrl: './transactions-page.component.scss',
})
export class TransactionsPageComponent implements OnInit {
  private readonly financeApi = inject(FinanceApiService);
  private readonly formBuilder = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly operations = signal<Operation[]>([]);
  protected readonly categories = signal<ExpenseCategory[]>([]);
  protected readonly filter = signal<OperationFilter>('TOUTES');
  protected readonly selectedMonth = signal(this.currentMonth());
  protected readonly loading = signal(true);
  protected readonly submitting = signal(false);
  protected readonly formVisible = signal(false);
  protected readonly error = signal('');
  protected readonly success = signal('');
  protected readonly selectedType = signal<OperationType>('DEPENSE');
  protected readonly editingOperation = signal<Operation | null>(null);
  protected readonly monthlyReport = signal<MonthlyReport | null>(null);
  protected readonly monthOperations = computed(() =>
    filterOperations(this.operations(), this.selectedMonth(), 'TOUTES'),
  );
  protected readonly filteredOperations = computed(() =>
    filterOperations(this.operations(), this.selectedMonth(), this.filter()),
  );
  protected readonly totalIncome = computed(() =>
    sumAmounts(
      this.monthOperations()
        .filter((operation) => operation.type === 'REVENU')
        .map((operation) => operation.montant),
    ),
  );
  protected readonly totalExpenses = computed(() =>
    sumAmounts(
      this.monthOperations()
        .filter((operation) => operation.type === 'DEPENSE')
        .map((operation) => operation.montant),
    ),
  );
  protected readonly form = createOperationForm(this.formBuilder, this.today());

  ngOnInit(): void {
    this.route.queryParamMap.pipe(takeUntilDestroyed(this.destroyRef)).subscribe((params) => {
      if (params.get('action') === 'new') {
        this.formVisible.set(true);
      }
    });
    this.loadData();
    this.loadMonthlyReport(this.selectedMonth());
  }

  protected loadData(): void {
    this.loading.set(true);
    this.error.set('');

    forkJoin({
      operations: this.financeApi.getOperations(),
      categories: this.financeApi.getCategories(),
    }).subscribe({
      next: ({ operations, categories }) => {
        this.operations.set(operations);
        this.categories.set(categories);
        this.loading.set(false);
      },
      error: (error: unknown) => {
        this.error.set(getApiErrorMessage(error, 'Les données n’ont pas pu être chargées.'));
        this.loading.set(false);
      },
    });
  }

  protected setFilter(filter: OperationFilter): void {
    this.filter.set(filter);
  }

  protected setMonth(month: string): void {
    if (/^\d{4}-\d{2}$/.test(month)) {
      this.selectedMonth.set(month);
      this.loadMonthlyReport(month);
    }
  }

  protected exportMonthlyReport(): void {
    const monthValue = this.selectedMonth();
    const [year, month] = monthValue.split('-').map(Number);
    this.financeApi.generateMonthlyReport(year, month).subscribe({
      next: (report) => {
        if (this.selectedMonth() === monthValue) this.monthlyReport.set(report);
        const csv = buildMonthlyCsv(
          filterOperations(this.operations(), monthValue, 'TOUTES'),
          report,
        );
        const url = URL.createObjectURL(new Blob([csv], { type: 'text/csv;charset=utf-8' }));
        const link = document.createElement('a');
        link.href = url;
        link.download = `rapport-financier-${monthValue}.csv`;
        document.body.append(link);
        link.click();
        link.remove();
        window.setTimeout(() => URL.revokeObjectURL(url), 1_000);
      },
      error: (error: unknown) =>
        this.error.set(getApiErrorMessage(error, 'Le rapport mensuel n’a pas pu être exporté.')),
    });
  }

  protected openForm(type: OperationType = 'DEPENSE'): void {
    this.editingOperation.set(null);
    this.selectedType.set(type);
    this.success.set('');
    this.error.set('');
    this.form.reset({ montant: null, date: this.today(), description: '', categorieId: null });
    this.formVisible.set(true);
  }

  protected editOperation(operation: Operation): void {
    this.editingOperation.set(operation);
    this.selectedType.set(operation.type);
    this.success.set('');
    this.error.set('');
    this.form.reset({
      montant: operation.montant,
      date: operation.date,
      description: operation.description,
      categorieId: operation.categorieId,
    });
    this.formVisible.set(true);
  }

  protected closeForm(): void {
    this.formVisible.set(false);
    if (this.route.snapshot.queryParamMap.has('action')) {
      void this.router.navigate([], {
        relativeTo: this.route,
        queryParams: { action: null },
        queryParamsHandling: 'merge',
        replaceUrl: true,
      });
    }
    this.form.reset({
      montant: null,
      date: this.today(),
      description: '',
      categorieId: null,
    });
    this.editingOperation.set(null);
  }

  protected submitOperation(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.getRawValue();
    if (value.montant === null) {
      return;
    }

    const request: OperationRequest = {
      montant: value.montant,
      date: value.date ?? this.today(),
      description: value.description?.trim() ?? '',
      categorieId: this.selectedType() === 'DEPENSE' ? value.categorieId : null,
    };

    this.submitting.set(true);
    this.error.set('');
    const editing = this.editingOperation();
    const saveOperation = editing
      ? this.selectedType() === 'REVENU'
        ? this.financeApi.updateIncome(editing.idOperation, request)
        : this.financeApi.updateExpense(editing.idOperation, request)
      : this.selectedType() === 'REVENU'
        ? this.financeApi.createIncome(request)
        : this.financeApi.createExpense(request);

    saveOperation.subscribe({
      next: (operation) => {
        this.submitting.set(false);
        this.closeForm();
        this.success.set(
          editing
            ? 'Opération modifiée avec succès.'
            : operation.type === 'REVENU'
              ? 'Revenu ajouté avec succès.'
              : 'Dépense ajoutée avec succès.',
        );
        this.loadMonthlyReport(this.selectedMonth());
        this.loadData();
      },
      error: (error: unknown) => {
        this.submitting.set(false);
        this.error.set(getApiErrorMessage(error, 'Cette opération n’a pas pu être enregistrée.'));
      },
    });
  }

  protected deleteOperation(operation: Operation): void {
    if (!window.confirm('Supprimer définitivement cette opération ?')) return;
    this.error.set('');
    const removeOperation =
      operation.type === 'REVENU'
        ? this.financeApi.deleteIncome(operation.idOperation)
        : this.financeApi.deleteExpense(operation.idOperation);
    removeOperation.subscribe({
      next: () => {
        this.success.set('Opération supprimée.');
        this.loadMonthlyReport(this.selectedMonth());
        this.loadData();
      },
      error: (error: unknown) =>
        this.error.set(getApiErrorMessage(error, 'L’opération n’a pas pu être supprimée.')),
    });
  }

  protected hasError(controlName: 'montant' | 'date' | 'description'): boolean {
    const control = this.form.controls[controlName];
    return control.invalid && (control.touched || control.dirty);
  }

  private loadMonthlyReport(monthValue: string): void {
    const [year, month] = monthValue.split('-').map(Number);
    this.financeApi.generateMonthlyReport(year, month).subscribe({
      next: (report) => {
        if (this.selectedMonth() === monthValue) this.monthlyReport.set(report);
      },
      error: (error: unknown) => {
        if (this.selectedMonth() === monthValue) {
          this.error.set(getApiErrorMessage(error, 'Le rapport mensuel n’a pas pu être chargé.'));
        }
      },
    });
  }

  private today(): string {
    const date = new Date();
    return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`;
  }

  private currentMonth(): string {
    const date = new Date();
    return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}`;
  }
}
