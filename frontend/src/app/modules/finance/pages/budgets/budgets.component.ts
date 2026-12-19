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
          <input class="input" type="month" [value]="month()" (change)="onMonthChange($any($event).target.value)">
        </label>
      </header>

      @if (error()) { <p class="error">{{ error() | t }}</p> }

      @if (isAdmin()) {
        <div class="new-budget">
          <select class="input" [(ngModel)]="newCategoryId">
            <option [ngValue]="null" disabled>{{ 'budgets.category' | t }}</option>
            @for (category of categories(); track category.id) {
              <option [ngValue]="category.id">{{ category.name }}</option>
            }
          </select>
          <input class="input" type="number" min="1" step="0.01" [(ngModel)]="newLimit" placeholder="0.00">
          <button class="btn" (click)="create()">{{ 'budgets.save' | t }}</button>
        </div>
      }

      @if (budgets().length === 0) {
        <p class="hint">{{ 'budgets.empty' | t }}</p>
      } @else {
        <table class="table">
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
                    <input class="input" type="number" min="1" step="0.01" [(ngModel)]="limits[budget.categoryId]">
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
                    <button class="btn" (click)="save(budget.categoryId)">{{ 'budgets.save' | t }}</button>
                    <button class="btn btn-danger" (click)="remove(budget.categoryId)">{{ 'budgets.delete' | t }}</button>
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
    .bar { height: 5px; border-radius: 3px; background: var(--surface-2); margin-top: 0.25rem; overflow: hidden; }
    .fill { height: 100%; background: var(--accent); }
    td.over { color: var(--danger); }
    td.over .fill { background: var(--danger); }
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
