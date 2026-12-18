import { Routes } from '@angular/router';
import { LayoutComponent } from './components/layout/layout.component';
import { DashboardComponent } from './pages/dashboard/dashboard.component';
import { TransactionsComponent } from './pages/transactions/transactions.component';
import { ImportComponent } from './pages/import/import.component';
import { AccountsComponent } from './pages/accounts/accounts.component';
import { AnalyticsComponent } from './pages/analytics/analytics.component';
import { SettingsComponent } from './pages/settings/settings.component';
import { LoginComponent } from './pages/login/login.component';
import { SetupComponent } from './pages/setup/setup.component';
import { InviteComponent } from './pages/invite/invite.component';
import { ResetComponent } from './pages/reset/reset.component';
import { MembersComponent } from './pages/members/members.component';
import { BudgetsComponent } from './pages/budgets/budgets.component';
import { BillsComponent } from './pages/bills/bills.component';
import { PlanningComponent } from './pages/planning/planning.component';
import { adminGuard, authGuard } from './guards/auth.guard';

export const routes: Routes = [
  { path: 'setup', component: SetupComponent },
  { path: 'login', component: LoginComponent },
  { path: 'invite/:token', component: InviteComponent },
  { path: 'reset/:token', component: ResetComponent },
  {
    path: '',
    component: LayoutComponent,
    canActivate: [authGuard],
    children: [
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
      { path: 'dashboard', component: DashboardComponent },
      { path: 'transactions', component: TransactionsComponent },
      { path: 'import', component: ImportComponent },
      { path: 'accounts', component: AccountsComponent },
      { path: 'analytics', component: AnalyticsComponent },
      { path: 'budgets', component: BudgetsComponent },
      { path: 'bills', component: BillsComponent },
      { path: 'planning', component: PlanningComponent },
      { path: 'settings', component: SettingsComponent },
      { path: 'members', component: MembersComponent, canActivate: [adminGuard] }
    ]
  },
  { path: '**', redirectTo: '' }
];
