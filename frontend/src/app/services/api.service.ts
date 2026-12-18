import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  Account, CreateAccountRequest, Transaction, TransactionFilter, TransactionPage,
  UpdateTransactionCategoryRequest, BulkRecategorizeRequest, BulkRecategorizeResponse,
  ImportPreviewDto, ImportResultDto, DashboardDto, AnalyticsDto, Category,
  LoginRequest, MemberDto, SetupStatus, SetupRequest, InviteInfo, InviteCreated,
  InviteAcceptRequest, ResetPasswordResponse, BudgetStatus, BillDto, BillCandidate, TrackBillRequest,
  GoalDto, GoalRequest, DebtDto, DebtRequest, NetWorthDto
} from '../models';

@Injectable({
  providedIn: 'root'
})
export class ApiService {
  private apiUrl = '/api';

  constructor(private http: HttpClient) {}

  // ==================== Identity ====================
  getSetupStatus(): Observable<SetupStatus> {
    return this.http.get<SetupStatus>(`${this.apiUrl}/setup/status`);
  }

  setup(request: SetupRequest): Observable<MemberDto> {
    return this.http.post<MemberDto>(`${this.apiUrl}/setup`, request);
  }

  login(request: LoginRequest): Observable<MemberDto> {
    return this.http.post<MemberDto>(`${this.apiUrl}/auth/login`, request);
  }

  logout(): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}/auth/logout`, {});
  }

  me(): Observable<MemberDto> {
    return this.http.get<MemberDto>(`${this.apiUrl}/auth/me`);
  }

  inviteInfo(token: string): Observable<InviteInfo> {
    return this.http.get<InviteInfo>(`${this.apiUrl}/invites/${token}`);
  }

  acceptInvite(token: string, request: InviteAcceptRequest): Observable<MemberDto> {
    return this.http.post<MemberDto>(`${this.apiUrl}/invites/${token}/accept`, request);
  }

  createInvite(request: { email: string; role: string }): Observable<InviteCreated> {
    return this.http.post<InviteCreated>(`${this.apiUrl}/invites`, request);
  }

  listMembers(): Observable<MemberDto[]> {
    return this.http.get<MemberDto[]>(`${this.apiUrl}/members`);
  }

  resetMemberPassword(id: number): Observable<ResetPasswordResponse> {
    return this.http.post<ResetPasswordResponse>(`${this.apiUrl}/members/${id}/reset-password`, {});
  }

  completePasswordReset(token: string, request: { password: string }): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}/auth/password-reset/${token}`, request);
  }

  // ==================== Accounts ====================
  getAccounts(): Observable<Account[]> {
    return this.http.get<Account[]>(`${this.apiUrl}/finance/accounts`);
  }

  getAccount(id: number): Observable<Account> {
    return this.http.get<Account>(`${this.apiUrl}/finance/accounts/${id}`);
  }

  createAccount(request: CreateAccountRequest): Observable<Account> {
    return this.http.post<Account>(`${this.apiUrl}/finance/accounts`, request);
  }

  updateAccount(id: number, request: Partial<Account>): Observable<Account> {
    return this.http.put<Account>(`${this.apiUrl}/finance/accounts/${id}`, request);
  }

  deleteAccount(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/finance/accounts/${id}`);
  }

  // ==================== Transactions ====================
  getTransactions(filter?: TransactionFilter): Observable<TransactionPage> {
    let params = new HttpParams();
    if (filter) {
      if (filter.accountId) params = params.set('accountId', filter.accountId.toString());
      if (filter.search) params = params.set('search', filter.search);
      if (filter.direction && filter.direction !== 'all') params = params.set('direction', filter.direction);
      if (filter.dateFrom) params = params.set('dateFrom', filter.dateFrom);
      if (filter.dateTo) params = params.set('dateTo', filter.dateTo);
      if (filter.page !== undefined) params = params.set('page', filter.page.toString());
      if (filter.size) params = params.set('size', filter.size.toString());
      if (filter.sort) params = params.set('sort', filter.sort);
    }
    return this.http.get<TransactionPage>(`${this.apiUrl}/finance/transactions`, { params });
  }

  getTransaction(id: number, accountId: number): Observable<Transaction> {
    return this.http.get<Transaction>(`${this.apiUrl}/finance/transactions/${id}`, {
      params: new HttpParams().set('accountId', accountId.toString())
    });
  }

  updateTransactionCategory(accountId: number, transactionId: number, request: UpdateTransactionCategoryRequest): Observable<Transaction> {
    return this.http.put<Transaction>(
      `${this.apiUrl}/finance/transactions/${transactionId}/category`,
      request,
      { params: new HttpParams().set('accountId', accountId.toString()) }
    );
  }

  bulkRecategorize(accountId: number, request: BulkRecategorizeRequest): Observable<BulkRecategorizeResponse> {
    return this.http.post<BulkRecategorizeResponse>(
      `${this.apiUrl}/finance/transactions/recategorize`,
      request,
      { params: new HttpParams().set('accountId', accountId.toString()) }
    );
  }

  archiveTransaction(accountId: number, transactionId: number): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}/finance/transactions/${transactionId}`,
      { params: new HttpParams().set('accountId', accountId.toString()) }
    );
  }

  // ==================== Import ====================
  uploadFile(accountId: number, file: File): Observable<ImportPreviewDto> {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.post<ImportPreviewDto>(
      `${this.apiUrl}/finance/accounts/${accountId}/import/preview`, formData);
  }

  confirmImport(accountId: number, importId: string): Observable<ImportResultDto> {
    return this.http.post<ImportResultDto>(
      `${this.apiUrl}/finance/accounts/${accountId}/import/confirm`, { importId });
  }

  // ==================== Budgets & bills ====================
  getBudgets(month: string): Observable<BudgetStatus[]> {
    return this.http.get<BudgetStatus[]>(`${this.apiUrl}/finance/budgets`, { params: { month } });
  }

  setBudget(categoryId: number, month: string, limitAmount: number): Observable<BudgetStatus> {
    return this.http.put<BudgetStatus>(`${this.apiUrl}/finance/budgets/${categoryId}`,
      { limitAmount }, { params: { month } });
  }

  deleteBudget(categoryId: number, month: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/finance/budgets/${categoryId}`, { params: { month } });
  }

  getBills(): Observable<BillDto[]> {
    return this.http.get<BillDto[]>(`${this.apiUrl}/finance/bills`);
  }

  getBillCandidates(): Observable<BillCandidate[]> {
    return this.http.get<BillCandidate[]>(`${this.apiUrl}/finance/bills/candidates`);
  }

  trackBill(request: TrackBillRequest): Observable<BillDto> {
    return this.http.post<BillDto>(`${this.apiUrl}/finance/bills`, request);
  }

  archiveBill(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/finance/bills/${id}`);
  }

  // ==================== Planning ====================
  getGoals(): Observable<GoalDto[]> {
    return this.http.get<GoalDto[]>(`${this.apiUrl}/finance/goals`);
  }

  createGoal(request: GoalRequest): Observable<GoalDto> {
    return this.http.post<GoalDto>(`${this.apiUrl}/finance/goals`, request);
  }

  archiveGoal(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/finance/goals/${id}`);
  }

  getDebts(): Observable<DebtDto[]> {
    return this.http.get<DebtDto[]>(`${this.apiUrl}/finance/debts`);
  }

  createDebt(request: DebtRequest): Observable<DebtDto> {
    return this.http.post<DebtDto>(`${this.apiUrl}/finance/debts`, request);
  }

  archiveDebt(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/finance/debts/${id}`);
  }

  getNetWorth(): Observable<NetWorthDto> {
    return this.http.get<NetWorthDto>(`${this.apiUrl}/finance/net-worth`);
  }

  // ==================== Dashboard ====================
  getDashboard(dateRange?: string): Observable<DashboardDto> {
    const params = dateRange ? new HttpParams().set('dateRange', dateRange) : undefined;
    return this.http.get<DashboardDto>(`${this.apiUrl}/dashboard`, { params });
  }

  // ==================== Analytics ====================
  getAnalytics(dateRange?: string): Observable<AnalyticsDto> {
    const params = dateRange ? new HttpParams().set('dateRange', dateRange) : undefined;
    return this.http.get<AnalyticsDto>(`${this.apiUrl}/analytics`, { params });
  }

  getCategoryBreakdown(dateRange?: string): Observable<any> {
    const params = dateRange ? new HttpParams().set('dateRange', dateRange) : undefined;
    return this.http.get<any>(`${this.apiUrl}/analytics/categories`, { params });
  }

  getTopMerchants(limit: number = 10): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/analytics/merchants`, {
      params: new HttpParams().set('limit', limit.toString())
    });
  }

  getMonthlyTrend(months: number = 6): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/analytics/trends`, {
      params: new HttpParams().set('months', months.toString())
    });
  }

  // ==================== Categories ====================
  getCategories(): Observable<Category[]> {
    return this.http.get<Category[]>(`${this.apiUrl}/finance/categories`);
  }

  createCategory(name: string): Observable<Category> {
    return this.http.post<Category>(`${this.apiUrl}/finance/categories`, { name });
  }

  deleteCategory(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/categories/${id}`);
  }
}
