import { HttpClient, HttpErrorResponse, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { forkJoin, map, Observable } from 'rxjs';
import { CreateCategoryRequest, ExpenseCategory } from '../models/category.model';
import { Operation, OperationRequest } from '../models/operation.model';
import { Budget, BudgetRequest } from '../models/budget.model';
import { MonthlyReport } from '../models/report.model';

@Injectable({ providedIn: 'root' })
export class FinanceApiService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = '/api';

  getCategories(): Observable<ExpenseCategory[]> {
    return this.http.get<ExpenseCategory[]>(`${this.apiUrl}/categories`);
  }

  createCategory(request: CreateCategoryRequest): Observable<ExpenseCategory> {
    return this.http.post<ExpenseCategory>(`${this.apiUrl}/categories`, request);
  }

  updateCategory(id: number, request: CreateCategoryRequest): Observable<ExpenseCategory> {
    return this.http.put<ExpenseCategory>(`${this.apiUrl}/categories/${id}`, request);
  }

  deleteCategory(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/categories/${id}`);
  }

  getIncome(): Observable<Operation[]> {
    return this.http.get<Operation[]>(`${this.apiUrl}/revenus`);
  }

  getExpenses(): Observable<Operation[]> {
    return this.http.get<Operation[]>(`${this.apiUrl}/depenses`);
  }

  getOperations(): Observable<Operation[]> {
    return forkJoin({ income: this.getIncome(), expenses: this.getExpenses() }).pipe(
      map(({ income, expenses }) =>
        [...income, ...expenses].sort(
          (left, right) =>
            new Date(right.date).getTime() - new Date(left.date).getTime() ||
            right.idOperation - left.idOperation,
        ),
      ),
    );
  }

  createIncome(request: OperationRequest): Observable<Operation> {
    return this.http.post<Operation>(`${this.apiUrl}/revenus`, request);
  }

  createExpense(request: OperationRequest): Observable<Operation> {
    return this.http.post<Operation>(`${this.apiUrl}/depenses`, request);
  }

  updateIncome(id: number, request: OperationRequest): Observable<Operation> {
    return this.http.put<Operation>(`${this.apiUrl}/revenus/${id}`, request);
  }

  updateExpense(id: number, request: OperationRequest): Observable<Operation> {
    return this.http.put<Operation>(`${this.apiUrl}/depenses/${id}`, request);
  }

  deleteIncome(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/revenus/${id}`);
  }

  deleteExpense(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/depenses/${id}`);
  }

  getBudgets(annee: number, mois: number): Observable<Budget[]> {
    const params = new HttpParams().set('annee', annee).set('mois', mois);
    return this.http.get<Budget[]>(`${this.apiUrl}/budgets`, { params });
  }

  createBudget(request: BudgetRequest): Observable<Budget> {
    return this.http.post<Budget>(`${this.apiUrl}/budgets`, request);
  }

  updateBudget(id: number, request: BudgetRequest): Observable<Budget> {
    return this.http.put<Budget>(`${this.apiUrl}/budgets/${id}`, request);
  }

  deleteBudget(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/budgets/${id}`);
  }

  generateMonthlyReport(annee: number, mois: number): Observable<MonthlyReport> {
    return this.http.put<MonthlyReport>(`${this.apiUrl}/rapports/mensuels/${annee}/${mois}`, {});
  }
}

export function getApiErrorMessage(error: unknown, fallback: string): string {
  if (error instanceof HttpErrorResponse) {
    const apiMessage = error.error?.message;
    if (typeof apiMessage === 'string' && apiMessage.trim()) {
      return apiMessage;
    }

    if (error.status === 0) {
      return 'Impossible de joindre le serveur. Vérifiez que le backend est lancé.';
    }
  }

  return fallback;
}
