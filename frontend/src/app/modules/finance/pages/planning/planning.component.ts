import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { FinanceApiService } from '@modules/finance/services/finance-api.service';
import { AuthService } from '@modules/identity/services/auth.service';
import { TranslatePipe } from '@shared/i18n/translate.pipe';
import { Account, DebtDto, GoalDto, NetWorthDto } from '@shared/models';

@Component({
  selector: 'app-planning',
  standalone: true,
  imports: [CommonModule, FormsModule, TranslatePipe],
  template: `
    <section class="page">
      <h1>{{ 'planning.title' | t }}</h1>

      @if (netWorth(); as worth) {
        <div class="cards">
          <div class="card"><span>{{ 'planning.netWorth' | t }}</span><strong>{{ worth.netWorth | number: '1.2-2' }}</strong></div>
          <div class="card"><span>{{ 'planning.assets' | t }}</span><strong>{{ worth.assets | number: '1.2-2' }}</strong></div>
          <div class="card"><span>{{ 'planning.liabilities' | t }}</span><strong>{{ worth.liabilities | number: '1.2-2' }}</strong></div>
        </div>
      }

      <h2>{{ 'planning.goals' | t }}</h2>
      @if (goals().length === 0) {
        <p class="hint">{{ 'planning.noGoals' | t }}</p>
      } @else {
        <table>
          <thead>
            <tr>
              <th>{{ 'planning.name' | t }}</th>
              <th>{{ 'planning.target' | t }}</th>
              <th>{{ 'planning.progress' | t }}</th>
              <th>{{ 'planning.targetDate' | t }}</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            @for (goal of goals(); track goal.id) {
              <tr>
                <td>{{ goal.name }} @if (goal.achieved) { <span class="badge achieved">{{ 'planning.achieved' | t }}</span> }</td>
                <td>{{ goal.targetAmount | number: '1.2-2' }}</td>
                <td>
                  {{ goal.progress | number: '1.2-2' }}
                  <div class="bar"><div class="fill" [style.width.%]="goalPercent(goal)"></div></div>
                </td>
                <td>{{ goal.targetDate ?? '-' }}</td>
                <td>@if (isAdmin()) { <button class="ghost" (click)="archiveGoal(goal.id)">{{ 'planning.archive' | t }}</button> }</td>
              </tr>
            }
          </tbody>
        </table>
      }

      @if (isAdmin()) {
        <div class="form">
          <input placeholder="{{ 'planning.name' | t }}" [(ngModel)]="goalForm.name">
          <input type="number" min="1" step="0.01" placeholder="{{ 'planning.target' | t }}" [(ngModel)]="goalForm.targetAmount">
          <input type="date" [(ngModel)]="goalForm.targetDate">
          <select [(ngModel)]="goalForm.accountId">
            <option [ngValue]="null" disabled>{{ 'planning.account' | t }}</option>
            @for (account of accounts(); track account.id) {
              <option [ngValue]="account.id">{{ account.name }}</option>
            }
          </select>
          <button (click)="addGoal()">{{ 'planning.addGoal' | t }}</button>
        </div>
      }

      <h2>{{ 'planning.debts' | t }}</h2>
      @if (debts().length === 0) {
        <p class="hint">{{ 'planning.noDebts' | t }}</p>
      } @else {
        <table>
          <thead>
            <tr>
              <th>{{ 'planning.name' | t }}</th>
              <th>{{ 'planning.principal' | t }}</th>
              <th>{{ 'planning.rate' | t }}</th>
              <th>{{ 'planning.remaining' | t }}</th>
              <th>{{ 'planning.monthsLeft' | t }}</th>
              <th>{{ 'planning.payoff' | t }}</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            @for (debt of debts(); track debt.id) {
              <tr>
                <td>{{ debt.name }} @if (debt.paid) { <span class="badge achieved">{{ 'planning.paid' | t }}</span> }</td>
                <td>{{ debt.principal | number: '1.2-2' }}</td>
                <td>{{ debt.annualInterestRate | number: '1.2-2' }}</td>
                <td>{{ debt.remaining | number: '1.2-2' }}</td>
                <td>{{ debt.monthsLeft < 0 ? ('planning.never' | t) : debt.monthsLeft }}</td>
                <td>{{ debt.payoffDate ?? '-' }}</td>
                <td>@if (isAdmin()) { <button class="ghost" (click)="archiveDebt(debt.id)">{{ 'planning.archive' | t }}</button> }</td>
              </tr>
            }
          </tbody>
        </table>
      }

      @if (isAdmin()) {
        <div class="form">
          <input placeholder="{{ 'planning.name' | t }}" [(ngModel)]="debtForm.name">
          <input type="number" min="1" step="0.01" placeholder="{{ 'planning.principal' | t }}" [(ngModel)]="debtForm.principal">
          <input type="number" min="0" max="100" step="0.01" placeholder="{{ 'planning.rate' | t }}" [(ngModel)]="debtForm.annualInterestRate">
          <input type="number" min="1" step="0.01" placeholder="{{ 'planning.payment' | t }}" [(ngModel)]="debtForm.monthlyPayment">
          <input type="date" [(ngModel)]="debtForm.startedOn">
          <button (click)="addDebt()">{{ 'planning.addDebt' | t }}</button>
        </div>
      }
    </section>
  `,
  styles: [`
    .page { padding: 1.5rem; color: #cdd6f4; display: flex; flex-direction: column; gap: 1rem; }
    h1 { margin: 0; color: #9184d9; font-size: 1.3rem; }
    h2 { margin: 0.75rem 0 0; font-size: 1rem; opacity: 0.85; }
    table { width: 100%; border-collapse: collapse; font-size: 0.9rem; }
    th, td { text-align: left; padding: 0.5rem; border-bottom: 1px solid #2a2e40; vertical-align: middle; }
    th { opacity: 0.7; font-weight: 500; }
    .cards { display: flex; gap: 0.75rem; flex-wrap: wrap; }
    .card { display: flex; flex-direction: column; gap: 0.25rem; padding: 0.9rem 1.2rem; border-radius: 10px; background: #1e2130; min-width: 150px; }
    .card span { font-size: 0.8rem; opacity: 0.7; }
    .card strong { font-size: 1.2rem; }
    .form { display: flex; gap: 0.5rem; flex-wrap: wrap; }
    input, select { padding: 0.45rem; border-radius: 6px; border: 1px solid #3b3f55; background: #161826; color: inherit; }
    button { padding: 0.35rem 0.7rem; border: 0; border-radius: 6px; background: #9184d9; color: #161826; font-weight: 600; cursor: pointer; }
    button.ghost { background: transparent; color: #f38ba8; border: 1px solid #f38ba8; }
    .bar { height: 5px; border-radius: 3px; background: #2a2e40; margin-top: 0.25rem; overflow: hidden; }
    .fill { height: 100%; background: #9184d9; }
    .badge { padding: 0.1rem 0.4rem; border-radius: 4px; font-size: 0.75rem; }
    .badge.achieved { background: #a6e3a1; color: #161826; }
    .hint { opacity: 0.7; }
  `]
})
export class PlanningComponent implements OnInit {
  private api = inject(FinanceApiService);
  private auth = inject(AuthService);

  readonly isAdmin = this.auth.isAdmin;
  readonly netWorth = signal<NetWorthDto | null>(null);
  readonly goals = signal<GoalDto[]>([]);
  readonly debts = signal<DebtDto[]>([]);
  readonly accounts = signal<Account[]>([]);

  goalForm = { name: '', targetAmount: null as number | null, targetDate: '', accountId: null as number | null };
  debtForm = {
    name: '',
    principal: null as number | null,
    annualInterestRate: 0,
    monthlyPayment: null as number | null,
    startedOn: new Date().toISOString().slice(0, 10)
  };

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.api.getNetWorth().subscribe(worth => this.netWorth.set(worth));
    this.api.getGoals().subscribe(goals => this.goals.set(goals));
    this.api.getDebts().subscribe(debts => this.debts.set(debts));
    this.api.getAccounts().subscribe(accounts => this.accounts.set(accounts));
  }

  addGoal(): void {
    if (!this.goalForm.name || !this.goalForm.targetAmount || this.goalForm.accountId === null) {
      return;
    }
    this.api.createGoal({
      name: this.goalForm.name,
      targetAmount: this.goalForm.targetAmount,
      targetDate: this.goalForm.targetDate || null,
      accountId: this.goalForm.accountId
    }).subscribe(() => {
      this.goalForm = { name: '', targetAmount: null, targetDate: '', accountId: null };
      this.load();
    });
  }

  addDebt(): void {
    if (!this.debtForm.name || !this.debtForm.principal || !this.debtForm.monthlyPayment) {
      return;
    }
    this.api.createDebt({
      name: this.debtForm.name,
      principal: this.debtForm.principal,
      annualInterestRate: this.debtForm.annualInterestRate,
      monthlyPayment: this.debtForm.monthlyPayment,
      startedOn: this.debtForm.startedOn
    }).subscribe(() => {
      this.debtForm = {
        name: '',
        principal: null,
        annualInterestRate: 0,
        monthlyPayment: null,
        startedOn: new Date().toISOString().slice(0, 10)
      };
      this.load();
    });
  }

  archiveGoal(id: number): void {
    this.api.archiveGoal(id).subscribe(() => this.load());
  }

  archiveDebt(id: number): void {
    this.api.archiveDebt(id).subscribe(() => this.load());
  }

  goalPercent(goal: GoalDto): number {
    return goal.targetAmount > 0 ? Math.min(100, (goal.progress / goal.targetAmount) * 100) : 0;
  }
}
