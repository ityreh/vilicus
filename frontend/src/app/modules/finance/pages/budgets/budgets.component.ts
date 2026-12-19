import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { FinanceApiService } from '@modules/finance/services/finance-api.service';
import { AuthService } from '@modules/identity/services/auth.service';
import { TranslatePipe } from '@shared/i18n/translate.pipe';
import { BudgetStatus, Category } from '@shared/models';

@Component({
  selector: 'app-budgets',
  standalone: true,
  imports: [CommonModule, FormsModule, TranslatePipe],
  template: `
    <section class="page">
      <header>
        <h1>{{ 'budgets.title' | t }}</h1>
        <label>{{ 'budgets.month' | t }}
          <input type="month" [value]="month()" (change)="onMonthChange($any($event).target.value)">
        </label>
      </header>

      @if (error()) { <p class="error">{{ error() | t }}</p> }

      @if (isAdmin()) {
        <div class="new-budget">
          <select [(ngModel)]="newCategoryId">
            <option [ngValue]="null" disabled>{{ 'budgets.category' | t }}</option>
            @for (category of categories(); track category.id) {
              <option [ngValue]="category.id">{{ category.name }}</option>
            }
          </select>
          <input type="number" min="1" step="0.01" [(ngModel)]="newLimit" placeholder="0.00">
          <button (click)="create()">{{ 'budgets.save' | t }}</button>
        </div>
      }

      @if (budgets().length === 0) {
        <p class="hint">{{ 'budgets.empty' | t }}</p>
      } @else {
        <table>
          <thead>
            <tr>
              <th>{{ 'budgets.category' | t }}</th>
              <th>{{ 'budgets.limit' | t }}</th>
              <th>{{ 'budgets.spent' | t }}</th>
              <th>{{ 'budgets.remaining' | t }}</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            @for (budget of budgets(); track budget.categoryId) {
              <tr>
                <td>{{ budget.categoryName }}</td>
                <td>
                  @if (isAdmin()) {
                    <input type="number" min="1" step="0.01" [(ngModel)]="limits[budget.categoryId]">
                  } @else {
                    {{ budget.limitAmount | number: '1.2-2' }}
                  }
                </td>
                <td>{{ budget.spent | number: '1.2-2' }}</td>
                <td [class.over]="budget.remaining < 0">
                  {{ budget.remaining | number: '1.2-2' }}
                  <div class="bar"><div class="fill" [style.width.%]="percent(budget)"></div></div>
                </td>
                <td>
                  @if (isAdmin()) {
                    <button (click)="save(budget.categoryId)">{{ 'budgets.save' | t }}</button>
                    <button class="ghost" (click)="remove(budget.categoryId)">{{ 'budgets.delete' | t }}</button>
                  }
                </td>
              </tr>
            }
          </tbody>
        </table>
      }
    </section>
  `,
  styles: [`
    .page { padding: 1.5rem; color: #cdd6f4; display: flex; flex-direction: column; gap: 1rem; }
    header { display: flex; justify-content: space-between; align-items: center; gap: 1rem; flex-wrap: wrap; }
    h1 { margin: 0; color: #9184d9; font-size: 1.3rem; }
    input, select { padding: 0.45rem; border-radius: 6px; border: 1px solid #3b3f55; background: #161826; color: inherit; }
    table { width: 100%; border-collapse: collapse; font-size: 0.9rem; }
    th, td { text-align: left; padding: 0.5rem; border-bottom: 1px solid #2a2e40; vertical-align: middle; }
    th { opacity: 0.7; font-weight: 500; }
    button { padding: 0.35rem 0.7rem; border: 0; border-radius: 6px; background: #9184d9; color: #161826; font-weight: 600; cursor: pointer; margin-right: 0.25rem; }
    button.ghost { background: transparent; color: #f38ba8; border: 1px solid #f38ba8; }
    .bar { height: 5px; border-radius: 3px; background: #2a2e40; margin-top: 0.25rem; overflow: hidden; }
    .fill { height: 100%; background: #9184d9; }
    td.over { color: #f38ba8; }
    td.over .fill { background: #f38ba8; }
    .new-budget { display: flex; gap: 0.5rem; flex-wrap: wrap; }
    .hint { opacity: 0.7; }
    .error { color: #f38ba8; }
  `]
})
export class BudgetsComponent implements OnInit {
  private api = inject(FinanceApiService);
  private auth = inject(AuthService);

  readonly isAdmin = this.auth.isAdmin;
  readonly month = signal(new Date().toISOString().slice(0, 7));
  readonly budgets = signal<BudgetStatus[]>([]);
  readonly categories = signal<Category[]>([]);
  readonly error = signal('');
  limits: Record<number, number> = {};
  newCategoryId: number | null = null;
  newLimit: number | null = null;

  ngOnInit(): void {
    this.load();
    this.api.getCategories().subscribe(categories => this.categories.set(categories));
  }

  load(): void {
    this.api.getBudgets(this.month()).subscribe({
      next: budgets => {
        this.budgets.set(budgets);
        budgets.forEach(budget => this.limits[budget.categoryId] = budget.limitAmount);
      },
      error: () => this.error.set('error.generic')
    });
  }

  onMonthChange(month: string): void {
    this.month.set(month);
    this.load();
  }

  create(): void {
    if (this.newCategoryId === null || !this.newLimit) {
      return;
    }
    this.save(this.newCategoryId, this.newLimit);
    this.newCategoryId = null;
    this.newLimit = null;
  }

  save(categoryId: number, limit?: number): void {
    const value = limit ?? this.limits[categoryId];
    this.api.setBudget(categoryId, this.month(), value).subscribe({
      next: () => this.load(),
      error: () => this.error.set('error.generic')
    });
  }

  remove(categoryId: number): void {
    this.api.deleteBudget(categoryId, this.month()).subscribe(() => this.load());
  }

  percent(budget: BudgetStatus): number {
    return budget.limitAmount > 0 ? Math.min(100, (budget.spent / budget.limitAmount) * 100) : 0;
  }
}
