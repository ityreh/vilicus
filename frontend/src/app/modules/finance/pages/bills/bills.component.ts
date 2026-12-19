import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FinanceApiService } from '@modules/finance/services/finance-api.service';
import { AuthService } from '@modules/identity/services/auth.service';
import { TranslatePipe } from '@shared/i18n/translate.pipe';
import { BillCandidate, BillDto } from '@shared/models';

@Component({
  selector: 'app-bills',
  standalone: true,
  imports: [CommonModule, TranslatePipe],
  template: `
    <section class="page">
      <h1>{{ 'bills.title' | t }}</h1>

      @if (bills().length === 0) {
        <p class="hint">{{ 'bills.empty' | t }}</p>
      } @else {
        <table>
          <thead>
            <tr>
              <th>{{ 'bills.name' | t }}</th>
              <th>{{ 'bills.amount' | t }}</th>
              <th>{{ 'bills.cadence' | t }}</th>
              <th>{{ 'bills.nextDue' | t }}</th>
              <th>{{ 'bills.state' | t }}</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            @for (bill of bills(); track bill.id) {
              <tr>
                <td>{{ bill.name }}</td>
                <td>{{ bill.amount | number: '1.2-2' }}</td>
                <td>{{ 'cadence.' + bill.cadence | t }}</td>
                <td>{{ bill.nextDueDate }}</td>
                <td>
                  <span class="state" [class]="bill.state.toLowerCase()">{{ 'bills.state.' + bill.state | t }}</span>
                  @if (bill.paid) { <span class="paid">{{ 'bills.paid' | t }}</span> }
                </td>
                <td>
                  @if (isAdmin()) {
                    <button class="ghost" (click)="archive(bill)">{{ 'bills.archive' | t }}</button>
                  }
                </td>
              </tr>
            }
          </tbody>
        </table>
      }

      @if (isAdmin()) {
        <h2>{{ 'bills.candidates' | t }}</h2>
        @if (candidates().length === 0) {
          <p class="hint">{{ 'bills.noCandidates' | t }}</p>
        } @else {
          <table>
            <thead>
              <tr>
                <th>{{ 'bills.name' | t }}</th>
                <th>{{ 'bills.amount' | t }}</th>
                <th>{{ 'bills.cadence' | t }}</th>
                <th>{{ 'bills.occurrences' | t }}</th>
                <th>{{ 'bills.nextDue' | t }}</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              @for (candidate of candidates(); track candidate.counterparty) {
                <tr>
                  <td>{{ candidate.counterparty }}</td>
                  <td>{{ candidate.amount | number: '1.2-2' }}</td>
                  <td>{{ candidate.cadence ? ('cadence.' + candidate.cadence | t) : '?' }}</td>
                  <td>{{ candidate.occurrences }}</td>
                  <td>{{ candidate.nextDueDate ?? '?' }}</td>
                  <td>
                    <button [disabled]="!candidate.cadence" (click)="track(candidate)">{{ 'bills.track' | t }}</button>
                  </td>
                </tr>
              }
            </tbody>
          </table>
        }
      }
    </section>
  `,
  styles: [`
    .page { padding: 1.5rem; color: #cdd6f4; display: flex; flex-direction: column; gap: 1rem; }
    h1 { margin: 0; color: #9184d9; font-size: 1.3rem; }
    h2 { margin: 0.75rem 0 0; font-size: 1rem; opacity: 0.85; }
    table { width: 100%; border-collapse: collapse; font-size: 0.9rem; }
    th, td { text-align: left; padding: 0.5rem; border-bottom: 1px solid #2a2e40; }
    th { opacity: 0.7; font-weight: 500; }
    button { padding: 0.35rem 0.7rem; border: 0; border-radius: 6px; background: #9184d9; color: #161826; font-weight: 600; cursor: pointer; }
    button.ghost { background: transparent; color: #f38ba8; border: 1px solid #f38ba8; }
    button:disabled { opacity: 0.4; cursor: default; }
    .state { padding: 0.1rem 0.4rem; border-radius: 4px; font-size: 0.8rem; }
    .state.upcoming { background: #2a2e40; }
    .state.due { background: #f9e2af; color: #161826; }
    .state.overdue { background: #f38ba8; color: #161826; }
    .paid { margin-left: 0.35rem; font-size: 0.8rem; color: #a6e3a1; }
    .hint { opacity: 0.7; }
  `]
})
export class BillsComponent implements OnInit {
  private api = inject(FinanceApiService);
  private auth = inject(AuthService);

  readonly isAdmin = this.auth.isAdmin;
  readonly bills = signal<BillDto[]>([]);
  readonly candidates = signal<BillCandidate[]>([]);

  ngOnInit(): void {
    this.load();
    if (this.isAdmin()) {
      this.loadCandidates();
    }
  }

  load(): void {
    this.api.getBills().subscribe(bills => this.bills.set(bills));
  }

  loadCandidates(): void {
    this.api.getBillCandidates().subscribe(candidates => this.candidates.set(candidates));
  }

  track(candidate: BillCandidate): void {
    if (!candidate.cadence || !candidate.nextDueDate) {
      return;
    }
    this.api.trackBill({
      name: candidate.counterparty,
      amount: candidate.amount,
      cadence: candidate.cadence,
      nextDueDate: candidate.nextDueDate
    }).subscribe(() => {
      this.load();
      this.loadCandidates();
    });
  }

  archive(bill: BillDto): void {
    this.api.archiveBill(bill.id).subscribe(() => this.load());
  }
}
