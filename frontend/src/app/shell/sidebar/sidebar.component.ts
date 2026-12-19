import { Component, EventEmitter, Input, Output, computed, inject } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '@modules/identity/services/auth.service';
import {TranslatePipe} from '@shared/i18n/translate.pipe';

interface NavItem {
  labelKey: string;
  route?: string;
  disabled?: boolean;
}

interface NavGroup {
  titleKey?: string;
  items: NavItem[];
}

@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive, TranslatePipe],
  template: `
    <aside class="sidebar" [class.open]="open">
      @for (group of groups(); track $index) {
        <div class="group">
          @if (group.titleKey) { <span class="group-title">{{ group.titleKey | t }}</span> }
          @for (item of group.items; track item.labelKey) {
            @if (item.disabled) {
              <span class="item disabled" aria-disabled="true">{{ item.labelKey | t }}</span>
            } @else {
              <a class="item" [routerLink]="item.route" routerLinkActive="active" (click)="navigate.emit()">
                {{ item.labelKey | t }}
              </a>
            }
          }
        </div>
      }
    </aside>
  `,
  styles: [`
    .sidebar { width: 220px; flex: 0 0 220px; padding: 1rem 0.75rem; background: var(--surface);
      border-right: 1px solid var(--border); display: flex; flex-direction: column; gap: 1.25rem;
      height: calc(100vh - 53px); overflow-y: auto; position: sticky; top: 0; }
    .group { display: flex; flex-direction: column; gap: 0.15rem; }
    .group-title { font-size: 0.7rem; text-transform: uppercase; letter-spacing: 0.08em;
      color: var(--text-muted); padding: 0 0.6rem 0.25rem; }
    .item { display: block; padding: 0.45rem 0.6rem; border-radius: 8px; color: var(--text);
      text-decoration: none; font-size: 0.92rem; }
    .item:hover { background: var(--surface-2); }
    .item.active { background: var(--accent); color: var(--accent-contrast); font-weight: 600; }
    .item.disabled { color: var(--text-muted); opacity: 0.55; cursor: not-allowed; }
    @media (max-width: 880px) {
      .sidebar { position: fixed; left: 0; top: 53px; bottom: 0; height: auto; z-index: 20;
        transform: translateX(-100%); transition: transform 0.2s ease; }
      .sidebar.open { transform: translateX(0); }
    }
  `]
})
export class SidebarComponent {
  private auth = inject(AuthService);

  @Input() open = false;
  @Output() navigate = new EventEmitter<void>();

  readonly groups = computed<NavGroup[]>(() => {
    const role = this.auth.member()?.role;
    const admin = role === 'ADMIN';
    const child = role === 'CHILD';

    const household: NavItem[] = [
      { labelKey: 'nav.finance.dashboard', route: '/dashboard' },
      { labelKey: 'nav.finance.accounts', route: '/accounts' },
      { labelKey: 'nav.finance.transactions', route: '/transactions' },
      { labelKey: 'nav.finance.import', route: '/import' }
    ];
    if (!child) {
      household.push(
        { labelKey: 'nav.finance.budgets', route: '/budgets' },
        { labelKey: 'nav.finance.bills', route: '/bills' },
        { labelKey: 'nav.finance.planning', route: '/planning' });
    }

    const adminItems: NavItem[] = admin
      ? [{ labelKey: 'nav.members', route: '/members' }, { labelKey: 'nav.settings', route: '/settings' }]
      : [{ labelKey: 'nav.settings', route: '/settings' }];

    return [
      { titleKey: 'nav.group.finance', items: household },
      {
        titleKey: 'nav.group.modules',
        items: [
          { labelKey: 'module.calendar', disabled: true },
          { labelKey: 'module.lists', disabled: true },
          { labelKey: 'module.movies', disabled: true },
          { labelKey: 'module.tasks', disabled: true },
          { labelKey: 'module.fitness', disabled: true }
        ]
      },
      { titleKey: 'nav.group.admin', items: adminItems }
    ];
  });
}
