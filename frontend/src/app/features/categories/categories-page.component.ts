import { CurrencyPipe } from '@angular/common';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { ExpenseCategory } from '../../core/models/category.model';
import { Operation } from '../../core/models/operation.model';
import { sumAmounts } from '../../core/utils/money';
import { FinanceApiService, getApiErrorMessage } from '../../core/services/finance-api.service';
import { AuthService } from '../../core/services/auth.service';

interface CategorySummary extends ExpenseCategory {
  operationCount: number;
  totalSpent: number;
}

@Component({
  selector: 'app-categories-page',
  imports: [CurrencyPipe, ReactiveFormsModule],
  templateUrl: './categories-page.component.html',
  styleUrl: './categories-page.component.scss',
})
export class CategoriesPageComponent implements OnInit {
  private readonly financeApi = inject(FinanceApiService);
  private readonly formBuilder = inject(FormBuilder);
  private readonly auth = inject(AuthService);

  protected readonly categories = signal<ExpenseCategory[]>([]);
  protected readonly ownerId = computed(() => this.auth.currentUser()?.idUtilisateur ?? null);
  protected readonly editingCategory = signal<ExpenseCategory | null>(null);
  private readonly expenses = signal<Operation[]>([]);
  protected readonly loading = signal(true);
  protected readonly submitting = signal(false);
  protected readonly error = signal('');
  protected readonly success = signal('');
  protected readonly search = signal('');
  protected readonly form = this.formBuilder.group({
    nom: ['', [Validators.required, Validators.maxLength(100)]],
  });
  protected readonly categorySummaries = computed<CategorySummary[]>(() => {
    const expenses = this.expenses();
    return this.categories()
      .map((category) => {
        const categoryExpenses = expenses.filter(
          (expense) => expense.categorieId === category.idCategorie,
        );
        return {
          ...category,
          operationCount: categoryExpenses.length,
          totalSpent: sumAmounts(categoryExpenses.map((expense) => expense.montant)),
        };
      })
      .filter((category) =>
        category.nom.toLowerCase().includes(this.search().trim().toLowerCase()),
      );
  });

  ngOnInit(): void {
    this.loadData();
  }

  protected loadData(): void {
    this.loading.set(true);
    this.error.set('');
    forkJoin({
      categories: this.financeApi.getCategories(),
      expenses: this.financeApi.getExpenses(),
    }).subscribe({
      next: ({ categories, expenses }) => {
        this.categories.set(categories);
        this.expenses.set(expenses);
        this.loading.set(false);
      },
      error: (error: unknown) => {
        this.error.set(getApiErrorMessage(error, 'Les catégories n’ont pas pu être chargées.'));
        this.loading.set(false);
      },
    });
  }

  protected updateSearch(value: string): void {
    this.search.set(value);
  }

  protected submitCategory(): void {
    this.form.markAllAsTouched();
    const nom = this.form.controls.nom.value?.trim() ?? '';
    if (!nom || nom.length > 100) {
      return;
    }

    this.submitting.set(true);
    this.error.set('');
    this.success.set('');
    const category = this.editingCategory();
    const saveCategory = category
      ? this.financeApi.updateCategory(category.idCategorie, { nom })
      : this.financeApi.createCategory({ nom });
    saveCategory.subscribe({
      next: (category) => {
        this.submitting.set(false);
        this.categories.update((categories) =>
          this.editingCategory()
            ? categories.map((item) =>
                item.idCategorie === category.idCategorie ? category : item,
              )
            : [...categories, category],
        );
        this.editingCategory.set(null);
        this.form.reset({ nom: '' });
        this.success.set(`La catégorie « ${category.nom} » a été enregistrée.`);
      },
      error: (error: unknown) => {
        this.submitting.set(false);
        this.error.set(getApiErrorMessage(error, 'La catégorie n’a pas pu être créée.'));
      },
    });
  }

  protected editCategory(category: ExpenseCategory): void {
    this.editingCategory.set(category);
    this.form.setValue({ nom: category.nom });
    this.error.set('');
    this.success.set('');
  }

  protected cancelEdit(): void {
    this.editingCategory.set(null);
    this.form.reset({ nom: '' });
  }

  protected deleteCategory(category: ExpenseCategory): void {
    if (!window.confirm(`Supprimer la catégorie « ${category.nom} » ?`)) return;
    this.error.set('');
    this.financeApi.deleteCategory(category.idCategorie).subscribe({
      next: () => {
        this.categories.update((items) =>
          items.filter((item) => item.idCategorie !== category.idCategorie),
        );
        this.success.set(`La catégorie « ${category.nom} » a été supprimée.`);
      },
      error: (error: unknown) =>
        this.error.set(getApiErrorMessage(error, 'La catégorie n’a pas pu être supprimée.')),
    });
  }
}
