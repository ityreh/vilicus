import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { FinanceApiService } from '@modules/finance/services/finance-api.service';
import { IdentityApiService } from '@modules/identity/services/identity-api.service';
import { AuthService } from '@modules/identity/services/auth.service';
import { TranslatePipe } from '@shared/i18n/translate.pipe';
import { PageHeaderComponent } from '@shared/ui/page-header.component';
import { MoneyPipe } from '@shared/ui/money.pipe';
import { Account, MemberDto } from '@shared/models';

@Component({
  selector: 'app-accounts',
  standalone: true,
  imports: [FormsModule, TranslatePipe, PageHeaderComponent, MoneyPipe],
  template: `
    <div class="page">
      <ui-page-header [title]="'accounts.title' | t" />

      @if (error()) { <p class="error">{{ error() | t }}</p> }

      @if (accounts().length === 0) {
        <div class="empty">{{ 'accounts.empty' | t }}</div>
      } @else {
        <table class="table">
          <thead>
            <tr>
              <th>{{ 'accounts.name' | t }}</th>
              <th>IBAN</th>
              <th>{{ 'accounts.type' | t }}</th>
              <th>{{ 'accounts.balance' | t }}</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            @for (account of accounts(); track account.id) {
              <tr>
                <td>
                  {{ account.name }}
                  @if (account.shared) { <span class="badge">{{ 'accounts.shared' | t }}</span> }
                </td>
                <td class="muted">{{ account.iban }}</td>
                <td>{{ account.type }}</td>
                <td>{{ account.balance | money }}</td>
                <td>
                  @if (isAdmin()) {
                    <button class="btn btn-danger" (click)="archive(account)">{{ 'accounts.archive' | t }}</button>
                  }
                </td>
              </tr>
            }
          </tbody>
        </table>
      }

      @if (isAdmin()) {
        <h2>{{ 'accounts.add' | t }}</h2>
        <div class="card row form">
          <div class="field">
            <label>{{ 'accounts.name' | t }}</label>
            <input name="name" [(ngModel)]="form.name">
          </div>
          <div class="field">
            <label>IBAN</label>
            <input name="iban" [(ngModel)]="form.iban" placeholder="DE89 3704 0044 0532 0130 00">
          </div>
          <div class="field">
            <label>{{ 'accounts.type' | t }}</label>
            <select name="type" [(ngModel)]="form.type">
              <option value="BANK_ACCOUNT">Bank</option>
              <option value="SAVINGS">Savings</option>
              <option value="CASH">Cash</option>
              <option value="CREDIT_CARD">Credit card</option>
              <option value="INVESTMENT">Investment</option>
            </select>
          </div>
          <div class="field">
            <label>{{ 'accounts.owner' | t }}</label>
            <select name="owner" [(ngModel)]="form.ownerMemberId">
              @for (member of members(); track member.id) {
                <option [ngValue]="member.id">{{ member.displayName }}</option>
              }
            </select>
          </div>
          <div class="field">
            <label>{{ 'accounts.shared' | t }}</label>
            <input type="checkbox" name="shared" [(ngModel)]="form.shared">
          </div>
          <button class="btn" (click)="create()" [disabled]="!form.name || !form.iban || form.ownerMemberId === null">
            {{ 'accounts.add' | t }}
          </button>
        </div>
      }
    </div>
  `,
  styles: [`
    .form { align-items: flex-end; }
    .form .field { min-width: 150px; }
  `]
})
export class AccountsComponent implements OnInit {
  private api = inject(FinanceApiService);
  private identityApi = inject(IdentityApiService);
  private auth = inject(AuthService);

  readonly isAdmin = this.auth.isAdmin;
  readonly accounts = signal<Account[]>([]);
  readonly members = signal<MemberDto[]>([]);
  readonly error = signal('');

  form = {
    name: '',
    iban: '',
    type: 'BANK_ACCOUNT',
    ownerMemberId: null as number | null,
    shared: false
  };

  ngOnInit(): void {
    this.load();
    if (this.isAdmin()) {
      this.identityApi.listMembers().subscribe(members => {
        this.members.set(members);
        this.form.ownerMemberId = this.auth.member()?.id ?? members[0]?.id ?? null;
      });
    }
  }

  load(): void {
    this.api.getAccounts().subscribe(accounts => this.accounts.set(accounts));
  }

  create(): void {
    if (!this.form.ownerMemberId) {
      return;
    }
    this.error.set('');
    this.api.createAccount({
      name: this.form.name,
      iban: this.form.iban.replace(/\s+/g, '').toUpperCase(),
      type: this.form.type,
      currency: 'EUR',
      ownerMemberId: this.form.ownerMemberId,
      shared: this.form.shared
    }).subscribe({
      next: () => {
        this.form.name = '';
        this.form.iban = '';
        this.form.shared = false;
        this.load();
      },
      error: () => this.error.set('error.generic')
    });
  }

  archive(account: Account): void {
    this.api.deleteAccount(account.id).subscribe(() => this.load());
  }
}
