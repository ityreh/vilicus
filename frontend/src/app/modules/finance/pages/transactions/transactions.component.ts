import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { FinanceApiService } from '@modules/finance/services/finance-api.service';
import { TranslatePipe } from '@shared/i18n/translate.pipe';
import { PageHeaderComponent } from '@shared/ui/page-header.component';
import { MoneyPipe } from '@shared/ui/money.pipe';
import { Account, Category, Transaction, TransactionPage } from '@shared/models';

@Component({
  selector: 'app-transactions',
  standalone: true,
  imports: [FormsModule, TranslatePipe, PageHeaderComponent, MoneyPipe],
  template: `
    <div class="page">
      <ui-page-header [title]="'transactions.title' | t">
        <select class="input" [(ngModel)]="accountId" (ngModelChange)="load(0)">
          @for (account of accounts(); track account.id) {
            <option [ngValue]="account.id">{{ account.name }}</option>
          }
        </select>
      </ui-page-header>

      @if (pageData(); as page) {
        @if (page.content.length === 0) {
          <div class="empty">{{ 'transactions.empty' | t }}</div>
        } @else {
          <table class="table">
            <thead>
              <tr>
                <th>{{ 'transactions.date' | t }}</th>
                <th>{{ 'transactions.description' | t }}</th>
                <th>{{ 'transactions.amount' | t }}</th>
                <th>{{ 'transactions.category' | t }}</th>
                <th>{{ 'transactions.status' | t }}</th>
              </tr>
            </thead>
            <tbody>
              @for (tx of page.content; track tx.id) {
                <tr>
                  <td>{{ tx.txDate }}</td>
                  <td>{{ tx.counterparty || tx.description }}</td>
                  <td [class.credit]="tx.direction === 'CREDIT'">{{ tx.amount | money }}</td>
                  <td>
                    <select class="input" [ngModel]="tx.categoryId" (ngModelChange)="categorize(tx, $event)">
                      <option [ngValue]="null">-</option>
                      @for (category of categories(); track category.id) {
                        <option [ngValue]="category.id">{{ category.name }}</option>
                      }
                    </select>
                  </td>
                  <td><span class="badge">{{ tx.status }}</span></td>
                </tr>
              }
            </tbody>
          </table>

          <div class="row">
            <button class="btn btn-ghost" [disabled]="page.first" (click)="load(page.number - 1)">&#8249;</button>
            <span class="muted">{{ page.number + 1 }} / {{ page.totalPages || 1 }}</span>
            <button class="btn btn-ghost" [disabled]="page.last" (click)="load(page.number + 1)">&#8250;</button>
          </div>
        }
      }
    </div>
  `,
  styles: [`
    .credit { color: var(--success); }
  `]
})
export class TransactionsComponent implements OnInit {
  private api = inject(FinanceApiService);

  readonly accounts = signal<Account[]>([]);
  readonly categories = signal<Category[]>([]);
  readonly pageData = signal<TransactionPage | null>(null);

  accountId: number | null = null;
  pageSize = 25;

  ngOnInit(): void {
    this.api.getCategories().subscribe(categories => this.categories.set(categories));
    this.api.getAccounts().subscribe(accounts => {
      this.accounts.set(accounts);
      this.accountId = accounts[0]?.id ?? null;
      if (this.accountId) {
        this.load(0);
      }
    });
  }

  load(page: number): void {
    if (!this.accountId) {
      return;
    }
    this.api.getTransactions({ accountId: this.accountId, page, size: this.pageSize, sortBy: 'txDate,desc' })
      .subscribe(data => this.pageData.set(data));
  }

  categorize(transaction: Transaction, categoryId: number | null): void {
    if (!this.accountId || categoryId == null) {
      return;
    }
    this.api.updateTransactionCategory(this.accountId, transaction.id, categoryId)
      .subscribe(updated => {
        transaction.categoryId = updated.categoryId;
        transaction.status = updated.status;
      });
  }
}
