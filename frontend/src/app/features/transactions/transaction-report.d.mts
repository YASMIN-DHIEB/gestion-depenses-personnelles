import type { MonthlyReport } from '../../core/models/report.model';
import type { Operation, OperationType } from '../../core/models/operation.model';

export declare function filterOperations(
  operations: Operation[],
  month: string,
  filter: 'TOUTES' | OperationType,
): Operation[];

export declare function buildMonthlyCsv(operations: Operation[], report: MonthlyReport): string;
