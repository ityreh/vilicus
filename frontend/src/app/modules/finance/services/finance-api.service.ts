import { inject, Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  Account,
  BillCandidate,
  BillDto,
  BudgetStatus,
  Category,
  CreateAccountRequest,
  DebtDto,
  DebtRequest,
  GoalDto,
  GoalRequest,
  ImportPreviewDto,
  ImportResultDto,
  NetWorthDto,
  OverviewDto,
  TrackBillRequest,
  Transaction,
  TransactionPage
} from '@shared/models';

/** Finance endpoints: accounts, transactions, imports, budgets, bills, planning. */
@Injectable({ providedIn: 'root' })
export class FinanceApiService {
  private http = inject(HttpClient);
  private apiUrl = '/api/finance';

  // ==================== Accounts ====================
  getAccounts(): Observable<Account[]> {
    return this.http.get<Account[]>(`${this.apiUrl}/accounts`);
  }

  getAccount(id: number): Observable<Account> {
    return this.http.get<Account>(`${this.apiUrl}/accounts/${id}`);
  }

  createAccount(request: CreateAccountRequest): Observable<Account> {
    return this.http.post<Account>(`${this.apiUrl}/accounts`, request);
  }

  updateAccount(id: number, request: Partial<Account>): Observable<Account> {
    return this.http.put<Account>(`${this.apiUrl}/accounts/${id}`, request);
  }

  deleteAccount(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/accounts/${id}`);
  }

  // ==================== Transactions ====================
  getTransactions(filter: {
    accountId: number;
    page?: number;
    size?: number;
    sortBy?: string;
  }): Observable<TransactionPage> {
    let params = new HttpParams().set('accountId', filter.accountId.toString());
    if (filter.page !== undefined) params = params.set('page', filter.page.toString());
    if (filter.size !== undefined) params = params.set('size', filter.size.toString());
    if (filter.sortBy) params = params.set('sortBy', filter.sortBy);
    return this.http.get<TransactionPage>(`${this.apiUrl}/transactions`, { params });
  }

  getTransaction(accountId: number, id: number): Observable<Transaction> {
    return this.http.get<Transaction>(`${this.apiUrl}/transactions/${id}`,
      { params: new HttpParams().set('accountId', accountId.toString()) });
  }

  updateTransactionCategory(accountId: number, transactionId: number, categoryId: number): Observable<Transaction> {
    return this.http.put<Transaction>(
      `${this.apiUrl}/transactions/${transactionId}/category?accountId=${accountId}`,
      { categoryId });
  }

  bulkRecategorize(accountId: number, transactionIds: number[], categoryId: number): Observable<{ updatedCount: number }> {
    return this.http.post<{ updatedCount: number }>(`${this.apiUrl}/transactions/recategorize`,
      { accountId, transactionIds, categoryId });
  }

  // ==================== Import ====================
  uploadFile(accountId: number, file: File): Observable<ImportPreviewDto> {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.post<ImportPreviewDto>(
      `${this.apiUrl}/accounts/${accountId}/import/preview`, formData);
  }

  confirmImport(accountId: number, importId: string): Observable<ImportResultDto> {
    return this.http.post<ImportResultDto>(
      `${this.apiUrl}/accounts/${accountId}/import/confirm`, { importId });
  }

  // ==================== Categories ====================
  getCategories(): Observable<Category[]> {
    return this.http.get<Category[]>(`${this.apiUrl}/categories`);
  }

  // ==================== Overview ====================
  getOverview(month?: string): Observable<OverviewDto> {
    const params = month ? new HttpParams().set('month', month) : undefined;
    return this.http.get<OverviewDto>(`${this.apiUrl}/overview`, { params });
  }

  // ==================== Budgets ====================
  getBudgets(month: string): Observable<BudgetStatus[]> {
    return this.http.get<BudgetStatus[]>(`${this.apiUrl}/budgets`, { params: { month } });
  }

  setBudget(categoryId: number, month: string, limitAmount: number): Observable<BudgetStatus> {
    return this.http.put<BudgetStatus>(`${this.apiUrl}/budgets/${categoryId}`,
      { limitAmount }, { params: { month } });
  }

  deleteBudget(categoryId: number, month: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/budgets/${categoryId}`, { params: { month } });
  }

  // ==================== Bills ====================
  getBills(): Observable<BillDto[]> {
    return this.http.get<BillDto[]>(`${this.apiUrl}/bills`);
  }

  getBillCandidates(): Observable<BillCandidate[]> {
    return this.http.get<BillCandidate[]>(`${this.apiUrl}/bills/candidates`);
  }

  trackBill(request: TrackBillRequest): Observable<BillDto> {
    return this.http.post<BillDto>(`${this.apiUrl}/bills`, request);
  }

  archiveBill(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/bills/${id}`);
  }

  // ==================== Planning ====================
  getGoals(): Observable<GoalDto[]> {
    return this.http.get<GoalDto[]>(`${this.apiUrl}/goals`);
  }

  createGoal(request: GoalRequest): Observable<GoalDto> {
    return this.http.post<GoalDto>(`${this.apiUrl}/goals`, request);
  }

  archiveGoal(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/goals/${id}`);
  }

  getDebts(): Observable<DebtDto[]> {
    return this.http.get<DebtDto[]>(`${this.apiUrl}/debts`);
  }

  createDebt(request: DebtRequest): Observable<DebtDto> {
    return this.http.post<DebtDto>(`${this.apiUrl}/debts`, request);
  }

  archiveDebt(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/debts/${id}`);
  }

  getNetWorth(): Observable<NetWorthDto> {
    return this.http.get<NetWorthDto>(`${this.apiUrl}/net-worth`);
  }
}
