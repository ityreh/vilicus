// Identity Models
export type Role = 'ADMIN' | 'ADULT' | 'CHILD';

export interface LoginRequest {
  email: string;
  password: string;
}

export interface MemberDto {
  id: number;
  email: string;
  displayName: string;
  role: Role;
  enabled: boolean;
  modules: Record<string, boolean>;
}

export interface SetupStatus {
  needsSetup: boolean;
}

export interface SetupRequest {
  householdName: string;
  displayName: string;
  email: string;
  password: string;
}

export interface InviteInfo {
  email: string;
  role: Role;
  expiresAt: string;
}

export interface InviteCreated {
  token: string;
  expiresAt: string;
}

export interface InviteAcceptRequest {
  displayName: string;
  password: string;
}

export interface ResetPasswordResponse {
  token: string;
  expiresAt: string;
}

// Account Models
export interface Account {
  id: number;
  name: string;
  iban: string;
  balance: number;
  lastImportDate: string;
  type: string;
}

export interface CreateAccountRequest {
  name: string;
  iban: string;
  openingBalance: number;
}

// Transaction Models
export interface Transaction {
  id: number;
  accountId: number;
  txId: string;
  txDate: string;
  date: string;
  description: string;
  counterparty: string;
  amount: number;
  balance?: number;
  category: string | null;
  categoryId?: number;
  direction: 'income' | 'expense';
  status: 'imported' | 'categorized' | 'archived';
  reference?: string;
  notes?: string;
  importSource?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface TransactionFilter {
  search?: string;
  accountId?: number;
  categoryId?: number;
  direction?: 'all' | 'income' | 'expense';
  dateFrom?: string;
  dateTo?: string;
  page?: number;
  size?: number;
  sort?: string;
}

export interface TransactionPage {
  content: Transaction[];
  totalElements: number;
  totalPages: number;
  currentPage: number;
  pageSize: number;
}

export interface UpdateTransactionCategoryRequest {
  categoryId: number | null;
}

export interface BulkRecategorizeRequest {
  transactionIds: number[];
  categoryId: number;
}

export interface BulkRecategorizeResponse {
  updatedCount: number;
  categoryId: number;
  message: string;
}

// Import Models
export interface ImportPreviewTransaction {
  id: number;
  date: string;
  description: string;
  amount: number;
  isDuplicate: boolean;
}

export interface ImportPreviewDto {
  importId: string;
  transactions: ImportPreviewTransaction[];
  totalTransactions: number;
  duplicateCount: number;
  openingBalance?: number;
}

export interface ImportResultDto {
  importedCount: number;
  skippedCount: number;
  totalCount: number;
  message: string;
}

// Dashboard Models
export interface DashboardDto {
  accounts: Account[];
  recentTransactions: Transaction[];
  spendingByCategory: CategorySpending[];
  monthlyTrend: MonthlyTrend[];
}

export interface CategorySpending {
  category: string;
  amount: number;
  percentage: number;
}

export interface MonthlyTrend {
  month: string;
  income: number;
  expense: number;
}

// Analytics Models
export interface AnalyticsDto {
  spendingByCategory: CategorySpending[];
  topMerchants: TopMerchant[];
  monthlyData: MonthlyTrend[];
  totalSpending: number;
}

export interface TopMerchant {
  name: string;
  total: number;
  count: number;
}

// Category Models
export interface Category {
  id: number;
  name: string;
  userId: number;
}

// Error Response
export interface ErrorResponse {
  status: number;
  message: string;
  timestamp?: string;
}

// Budget & bill models
export type Cadence = 'WEEKLY' | 'MONTHLY' | 'QUARTERLY' | 'YEARLY';
export type BillState = 'UPCOMING' | 'DUE' | 'OVERDUE';

export interface BudgetStatus {
  categoryId: number;
  categoryName: string;
  limitAmount: number;
  spent: number;
  remaining: number;
}

export interface BillDto {
  id: number;
  name: string;
  amount: number;
  cadence: Cadence;
  nextDueDate: string;
  state: BillState;
  paid: boolean;
  accountId: number | null;
  categoryId: number | null;
}

export interface BillCandidate {
  counterparty: string;
  amount: number;
  cadence: Cadence | null;
  occurrences: number;
  lastSeen: string;
  nextDueDate: string | null;
}

export interface TrackBillRequest {
  name: string;
  amount: number;
  cadence: Cadence;
  nextDueDate: string;
  accountId?: number | null;
  categoryId?: number | null;
}

// Planning models
export interface GoalDto {
  id: number;
  name: string;
  targetAmount: number;
  targetDate: string | null;
  accountId: number;
  startedOn: string;
  progress: number;
  achieved: boolean;
  status: string;
}

export interface GoalRequest {
  name: string;
  targetAmount: number;
  targetDate?: string | null;
  accountId: number;
}

export interface DebtDto {
  id: number;
  name: string;
  principal: number;
  annualInterestRate: number;
  monthlyPayment: number;
  startedOn: string;
  remaining: number;
  monthsLeft: number;
  payoffDate: string | null;
  paid: boolean;
}

export interface DebtRequest {
  name: string;
  principal: number;
  annualInterestRate: number;
  monthlyPayment: number;
  startedOn: string;
}

export interface NetWorthDto {
  assets: number;
  liabilities: number;
  netWorth: number;
}
