import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, input, output } from '@angular/core';
import { Operation } from '../../core/models/operation.model';

@Component({
  selector: 'app-transaction-table',
  imports: [CurrencyPipe, DatePipe],
  template: `
    <div class="table-scroll">
      <table>
        <thead>
          <tr>
            <th>OPÉRATION</th>
            <th>CATÉGORIE</th>
            <th>DATE</th>
            <th class="amount-heading">MONTANT</th>
            @if (editable()) {
              <th class="actions-heading">ACTIONS</th>
            }
          </tr>
        </thead>
        <tbody>
          @for (operation of operations(); track operation.idOperation + operation.type) {
            <tr>
              <td>
                <div class="operation-cell">
                  <span class="operation-icon" [class.income-icon]="operation.type === 'REVENU'">
                    @if (operation.type === 'REVENU') {
                      <svg viewBox="0 0 24 24" aria-hidden="true">
                        <path d="M12 19V5m-6 6 6-6 6 6" />
                      </svg>
                    } @else {
                      <svg viewBox="0 0 24 24" aria-hidden="true">
                        <path d="M12 5v14m6-6-6 6-6-6" />
                      </svg>
                    }
                  </span>
                  <span class="operation-copy">
                    <strong>{{ operation.description }}</strong>
                    <small>{{ operation.type === 'REVENU' ? 'Revenu' : 'Dépense' }}</small>
                  </span>
                </div>
              </td>
              <td>
                <span class="category-label">{{ operation.categorieNom || 'Général' }}</span>
              </td>
              <td class="date-cell">{{ operation.date | date: 'd MMM yyyy' : '' : 'fr-TN' }}</td>
              <td class="amount-cell" [class.income-amount]="operation.type === 'REVENU'">
                {{ operation.type === 'REVENU' ? '+' : '−'
                }}{{ operation.montant | currency: 'TND' : 'symbol' : '1.3-3' : 'fr-TN' }}
              </td>
              @if (editable()) {
                <td class="row-actions">
                  <button
                    type="button"
                    (click)="edit.emit(operation)"
                    [attr.aria-label]="'Modifier ' + operation.description"
                  >
                    Modifier
                  </button>
                  <button
                    type="button"
                    (click)="remove.emit(operation)"
                    [attr.aria-label]="'Supprimer ' + operation.description"
                  >
                    Supprimer
                  </button>
                </td>
              }
            </tr>
          } @empty {
            <tr>
              <td [attr.colspan]="editable() ? 5 : 4" class="empty-row">
                Aucune opération pour le moment.
              </td>
            </tr>
          }
        </tbody>
      </table>
    </div>
  `,
  styles: `
    :host {
      display: block;
    }
    .table-scroll {
      overflow-x: auto;
    }
    table {
      width: 100%;
      border-collapse: collapse;
      text-align: left;
    }
    th {
      padding: 0 14px 12px;
      color: #94a19b;
      font-size: 9px;
      font-weight: 700;
      letter-spacing: 0.7px;
      white-space: nowrap;
    }
    th:first-child,
    td:first-child {
      padding-left: 2px;
    }
    td {
      padding: 13px 14px;
      border-top: 1px solid #eef1ef;
      color: #5e6d65;
      font-size: 11px;
      white-space: nowrap;
    }
    .operation-cell {
      display: flex;
      align-items: center;
      gap: 10px;
    }
    .operation-icon {
      display: grid;
      width: 32px;
      height: 32px;
      flex: 0 0 32px;
      place-items: center;
      border-radius: 10px;
      background: #fff0e8;
      color: #bd7548;
    }
    .operation-icon.income-icon {
      background: #eaf5ee;
      color: #31805b;
    }
    .operation-icon svg {
      width: 16px;
      fill: none;
      stroke: currentColor;
      stroke-linecap: round;
      stroke-linejoin: round;
      stroke-width: 1.8;
    }
    .operation-copy {
      display: grid;
      gap: 3px;
    }
    .operation-copy strong {
      max-width: 250px;
      overflow: hidden;
      color: #283d34;
      font-size: 11px;
      font-weight: 650;
      text-overflow: ellipsis;
    }
    .operation-copy small {
      color: #98a39d;
      font-size: 9px;
    }
    .category-label {
      display: inline-flex;
      padding: 5px 8px;
      border-radius: 20px;
      background: #f3f5f3;
      color: #68766f;
      font-size: 9px;
    }
    .date-cell {
      color: #7c8982;
    }
    .amount-heading,
    .amount-cell {
      text-align: right;
    }
    .amount-cell {
      color: #a85f42;
      font-weight: 700;
    }
    .amount-cell.income-amount {
      color: #2e7955;
    }
    .actions-heading,
    .row-actions {
      text-align: right;
    }
    .row-actions button {
      margin-left: 5px;
      padding: 5px 7px;
      border: 1px solid #e1e9e4;
      border-radius: 6px;
      background: white;
      color: #4a6556;
      font-size: 9px;
      cursor: pointer;
    }
    .row-actions button:last-child {
      color: #a64d40;
    }
    .empty-row {
      padding: 30px 8px;
      color: #89968f;
      text-align: center;
    }
    @media (max-width: 560px) {
      th,
      td {
        padding-right: 9px;
        padding-left: 9px;
      }
    }
  `,
})
export class TransactionTableComponent {
  readonly operations = input<Operation[]>([]);
  readonly editable = input(false);
  readonly edit = output<Operation>();
  readonly remove = output<Operation>();
}
