import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { FinanceApiService } from '@modules/finance/services/finance-api.service';
import { TranslatePipe } from '@shared/i18n/translate.pipe';
import { PageHeaderComponent } from '@shared/ui/page-header.component';
import { MoneyPipe } from '@shared/ui/money.pipe';
import { Account, ImportPreviewDto, ImportResultDto } from '@shared/models';

@Component({
  selector: 'app-import',
  standalone: true,
  imports: [FormsModule, TranslatePipe, PageHeaderComponent, MoneyPipe],
  template: `
    <div class="page">
      <ui-page-header [title]="'import.title' | t" />

      <div class="card row">
        <div class="field">
          <label>{{ 'import.account' | t }}</label>
          <select [(ngModel)]="accountId">
            <option [ngValue]="null" disabled>{{ 'import.chooseAccount' | t }}</option>
            @for (account of accounts(); track account.id) {
              <option [ngValue]="account.id">{{ account.name }}</option>
            }
          </select>
        </div>
        <div class="field">
          <label>{{ 'import.file' | t }}</label>
          <input type="file" accept=".xml,text/xml" (change)="onFile($event)">
        </div>
        <button class="btn" (click)="preview()" [disabled]="!accountId || !file || loading()">
          {{ 'import.preview' | t }}
        </button>
      </div>

      @if (error()) { <p class="error">{{ error() | t }}</p> }

      @if (previewData(); as p) {
        <div class="card stack">
          <h2>{{ p.fileName }}</h2>
          <p class="hint">
            IBAN {{ p.iban }}
            @if (p.statementDateFrom) { · {{ p.statementDateFrom }} - {{ p.statementDateTo }} }
          </p>
          <div class="row">
            <span class="badge badge-success">{{ p.newTransactionCount }} {{ 'import.new' | t }}</span>
            <span class="badge">{{ p.duplicateTransactionCount }} {{ 'import.duplicates' | t }}</span>
            <span class="badge">{{ p.totalTransactionCount }} {{ 'import.total' | t }}</span>
          </div>

          @if (p.transactionSample.length > 0) {
            <table class="table">
              <thead>
                <tr>
                  <th>{{ 'transactions.date' | t }}</th>
                  <th>{{ 'transactions.description' | t }}</th>
                  <th>{{ 'transactions.amount' | t }}</th>
                  <th>{{ 'import.status' | t }}</th>
                </tr>
              </thead>
              <tbody>
                @for (tx of p.transactionSample; track $index) {
                  <tr>
                    <td>{{ tx.txDate }}</td>
                    <td>{{ tx.counterparty || tx.description }}</td>
                    <td>{{ tx.amount | money }}</td>
                    <td><span class="badge" [class.badge-success]="tx.status === 'new'">{{ tx.status }}</span></td>
                  </tr>
                }
              </tbody>
            </table>
          }

          @for (warning of p.warnings; track $index) {
            <p class="error">{{ warning }}</p>
          }

          <button class="btn" (click)="confirm()" [disabled]="!p.canProceed || loading()">
            {{ 'import.confirm' | t }}
          </button>
        </div>
      }

      @if (result(); as r) {
        <div class="card">
          <strong>{{ r.importedCount }} {{ 'import.imported' | t }}</strong>
          <span class="muted"> - {{ r.message }}</span>
        </div>
      }
    </div>
  `
})
export class ImportComponent implements OnInit {
  private api = inject(FinanceApiService);

  readonly accounts = signal<Account[]>([]);
  readonly previewData = signal<ImportPreviewDto | null>(null);
  readonly result = signal<ImportResultDto | null>(null);
  readonly loading = signal(false);
  readonly error = signal('');

  accountId: number | null = null;
  file: File | null = null;

  ngOnInit(): void {
    this.api.getAccounts().subscribe(accounts => {
      this.accounts.set(accounts);
      this.accountId = accounts[0]?.id ?? null;
    });
  }

  onFile(event: Event): void {
    const input = event.target as HTMLInputElement;
    this.file = input.files?.[0] ?? null;
    this.previewData.set(null);
    this.result.set(null);
  }

  preview(): void {
    if (!this.accountId || !this.file) {
      return;
    }
    this.loading.set(true);
    this.error.set('');
    this.api.uploadFile(this.accountId, this.file).subscribe({
      next: preview => {
        this.previewData.set(preview);
        this.loading.set(false);
      },
      error: err => {
        this.loading.set(false);
        this.error.set(err.code ? `error.${err.code}` : 'error.generic');
      }
    });
  }

  confirm(): void {
    const preview = this.previewData();
    if (!this.accountId || !preview) {
      return;
    }
    this.loading.set(true);
    this.api.confirmImport(this.accountId, preview.importId).subscribe({
      next: result => {
        this.result.set(result);
        this.previewData.set(null);
        this.loading.set(false);
      },
      error: () => {
        this.loading.set(false);
        this.error.set('error.generic');
      }
    });
  }
}
