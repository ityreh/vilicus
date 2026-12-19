import { Routes } from '@angular/router';
import { adminGuard, authGuard } from '@shell/auth.guard';

export const routes: Routes = [
  { path: 'setup', loadComponent: () => import('@modules/identity/pages/setup/setup.component').then(m => m.SetupComponent) },
  { path: 'login', loadComponent: () => import('@modules/identity/pages/login/login.component').then(m => m.LoginComponent) },
  { path: 'invite/:token', loadComponent: () => import('@modules/identity/pages/invite/invite.component').then(m => m.InviteComponent) },
  { path: 'reset/:token', loadComponent: () => import('@modules/identity/pages/reset/reset.component').then(m => m.ResetComponent) },
  {
    path: '',
    loadComponent: () => import('@shell/layout/layout.component').then(m => m.LayoutComponent),
    canActivate: [authGuard],
    children: [
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
      { path: 'dashboard', loadComponent: () => import('@modules/finance/pages/dashboard/dashboard.component').then(m => m.DashboardComponent) },
      { path: 'accounts', loadComponent: () => import('@modules/finance/pages/accounts/accounts.component').then(m => m.AccountsComponent) },
      { path: 'transactions', loadComponent: () => import('@modules/finance/pages/transactions/transactions.component').then(m => m.TransactionsComponent) },
      { path: 'import', loadComponent: () => import('@modules/finance/pages/import/import.component').then(m => m.ImportComponent) },
      { path: 'budgets', loadComponent: () => import('@modules/finance/pages/budgets/budgets.component').then(m => m.BudgetsComponent) },
      { path: 'bills', loadComponent: () => import('@modules/finance/pages/bills/bills.component').then(m => m.BillsComponent) },
      { path: 'planning', loadComponent: () => import('@modules/finance/pages/planning/planning.component').then(m => m.PlanningComponent) },
      { path: 'settings', loadComponent: () => import('@modules/identity/pages/settings/settings.component').then(m => m.SettingsComponent) },
      { path: 'members', loadComponent: () => import('@modules/identity/pages/members/members.component').then(m => m.MembersComponent), canActivate: [adminGuard] }
    ]
  },
  { path: '**', redirectTo: '' }
];
