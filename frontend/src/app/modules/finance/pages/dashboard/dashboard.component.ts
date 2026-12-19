import { Component, inject, OnInit, signal } from '@angular/core';
import { FinanceApiService } from '@modules/finance/services/finance-api.service';
import { AuthService } from '@modules/identity/services/auth.service';
import { TranslatePipe } from '@shared/i18n/translate.pipe';
import { PageHeaderComponent } from '@shared/ui/page-header.component';
import { MoneyPipe } from '@shared/ui/money.pipe';
import { Account, NetWorthDto, OverviewDto } from '@shared/models';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [TranslatePipe, PageHeaderComponent, MoneyPipe],
  template: `
    <div class="page">
      <ui-page-header [title]="'dashboard.title' | t" />

      @if (planningVisible) {
        <div class="card-grid">
          <div class="card">
            <span class="muted">{{ 'dashboard.budgetLeft' | t }}</span>
            <strong class="big">{{ (overview()?.remainingTotal ?? 0) | money }}</strong>
          </div>
          <div class="card">
            <span class="muted">{{ 'dashboard.billsDueSoon' | t }}</span>
            <strong class="big">{{ overview()?.upcomingBills?.length ?? 0 }}</strong>
          </div>
          <div class="card">
            <span class="muted">{{ 'dashboard.overdueBills' | t }}</span>
            <strong class="big">{{ overview()?.overdueBills ?? 0 }}</strong>
          </div>
          <div class="card">
            <span class="muted">{{ 'dashboard.netWorth' | t }}</span>
            <strong class="big">{{ (netWorth()?.netWorth ?? 0) | money }}</strong>
          </div>
        </div>

        @if ((overview()?.upcomingBills ?? []).length > 0) {
          <h2>{{ 'dashboard.upcomingBills' | t }}</h2>
          <table class="table">
            <thead>
              <tr>
                <th>{{ 'bills.name' | t }}</th>
                <th>{{ 'bills.amount' | t }}</th>
                <th>{{ 'bills.nextDue' | t }}</th>
              </tr>
            </thead>
            <tbody>
              @for (bill of overview()!.upcomingBills; track bill.id) {
                <tr>
                  <td>{{ bill.name }}</td>
                  <td>{{ bill.amount | money }}</td>
                  <td>{{ bill.nextDueDate }}</td>
                </tr>
              }
            </tbody>
          </table>
        }
      }

      <h2>{{ 'dashboard.accounts' | t }}</h2>
      @if (accounts().length === 0) {
        <div class="empty">{{ 'dashboard.noAccounts' | t }}</div>
      } @else {
        <div class="card-grid">
          @for (account of accounts(); track account.id) {
            <div class="card account">
              <strong>{{ account.name }}</strong>
              <span class="muted">{{ account.iban }}</span>
              <span class="balance">{{ account.balance | money }}</span>
            </div>
          }
        </div>
      }
    </div>
  `,
  styles: [`
    .big { font-size: 1.4rem; }
    .account { display: flex; flex-direction: column; gap: 0.2rem; }
    .account .muted { font-size: 0.8rem; }
    .balance { font-size: 1.1rem; font-weight: 600; }
  `]
})
export class DashboardComponent implements OnInit {
  private api = inject(FinanceApiService);
  private auth = inject(AuthService);

  readonly planningVisible = this.auth.member()?.role !== 'CHILD';
  readonly overview = signal<OverviewDto | null>(null);
  readonly netWorth = signal<NetWorthDto | null>(null);
  readonly accounts = signal<Account[]>([]);

  ngOnInit(): void {
    this.api.getAccounts().subscribe(accounts => this.accounts.set(accounts));
    if (this.planningVisible) {
      this.api.getOverview().subscribe(overview => this.overview.set(overview));
      this.api.getNetWorth().subscribe(netWorth => this.netWorth.set(netWorth));
    }
  }
}
