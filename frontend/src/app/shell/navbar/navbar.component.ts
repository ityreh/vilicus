import { Component, EventEmitter, Output, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '@modules/identity/services/auth.service';
import { I18nService, Language } from '@shared/i18n/i18n.service';
import { TranslatePipe } from '@shared/i18n/translate.pipe';
import { BadgeComponent } from '@shared/ui/badge.component';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [FormsModule, TranslatePipe, BadgeComponent],
  template: `
    <nav class="navbar">
      <div class="left">
        <button class="burger" (click)="toggle.emit()" aria-label="Menu">&#9776;</button>
        <span class="brand">Vilicus</span>
      </div>

      <div class="right">
        <select class="lang" [value]="i18n.language()" (change)="setLanguage($any($event).target.value)"
                [attr.aria-label]="'common.language' | t">
          <option value="en">EN</option>
          <option value="de">DE</option>
        </select>

        @if (member(); as m) {
          <span class="who">
            <ui-badge [text]="('role.' + m.role) | t" [tone]="m.role === 'ADMIN' ? 'success' : 'neutral'" />
            <span class="name">{{ m.displayName }}</span>
          </span>
        }

        <button class="logout" (click)="logout()" [title]="'nav.logout' | t" [attr.aria-label]="'nav.logout' | t">
          &#9211;
        </button>
      </div>
    </nav>
  `,
  styles: [`
    .navbar { display: flex; justify-content: space-between; align-items: center; gap: 1rem;
      padding: 0.6rem 1rem; background: var(--surface); border-bottom: 1px solid var(--border); }
    .left { display: flex; align-items: center; gap: 0.75rem; }
    .brand { font-weight: 700; letter-spacing: 0.03em; color: var(--accent); }
    .right { display: flex; align-items: center; gap: 0.75rem; }
    .who { display: flex; align-items: center; gap: 0.4rem; font-size: 0.9rem; }
    .lang, .logout, .burger {
      background: transparent; border: 1px solid var(--border); border-radius: 8px;
      color: var(--text); padding: 0.3rem 0.55rem; cursor: pointer; font: inherit; }
    .burger { display: none; }
    @media (max-width: 880px) { .burger { display: inline-block; } .name { display: none; } }
  `]
})
export class NavbarComponent {
  private auth = inject(AuthService);
  private router = inject(Router);
  i18n = inject(I18nService);

  @Output() toggle = new EventEmitter<void>();

  readonly member = this.auth.member;

  setLanguage(language: string): void {
    this.i18n.setLanguage(language as Language);
  }

  logout(): void {
    this.auth.logout().subscribe({
      next: () => this.router.navigate(['/login']),
      error: () => this.router.navigate(['/login'])
    });
  }
}
