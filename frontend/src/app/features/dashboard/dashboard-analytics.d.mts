import type { Budget } from '../../core/models/budget.model';
import type { ExpenseCategory } from '../../core/models/category.model';
import type { Operation } from '../../core/models/operation.model';

export interface DashboardMonth {
  key: string;
  year: number;
  month: number;
  label: string;
}

export interface CategoryExpenseSummary {
  key: string;
  label: string;
  amount: number;
  percentage: number;
}

export interface BudgetHistoryPoint {
  key: string;
  label: string;
  budget: number | null;
  spent: number;
  difference: number | null;
  exceeded: boolean;
}

export function getLastSixMonths(referenceDate?: Date): DashboardMonth[];

export function summarizeCategoryExpenses(
  operations: Operation[],
  categories: ExpenseCategory[],
  month: string,
): CategoryExpenseSummary[];

export function buildBudgetHistory(
  months: DashboardMonth[],
  budgets: Budget[],
  operations: Operation[],
  scope: string,
): BudgetHistoryPoint[];
