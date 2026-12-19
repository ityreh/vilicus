import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { AuthService } from '@modules/identity/services/auth.service';
import { I18nService, Language } from '@shared/i18n/i18n.service';
import { TranslatePipe } from '@shared/i18n/translate.pipe';
import { PageHeaderComponent } from '@shared/ui/page-header.component';
import { BadgeComponent } from '@shared/ui/badge.component';

@Component({
  selector: 'app-settings',
  standalone: true,
  imports: [FormsModule, RouterLink, TranslatePipe, PageHeaderComponent, BadgeComponent],
  template: `
    <div class="page">
      <ui-page-header [title]="'settings.title' | t" />

      <div class="card stack">
        <h2>{{ 'settings.profile' | t }}</h2>
        @if (member(); as m) {
          <div class="row">
            <strong>{{ m.displayName }}</strong>
            <ui-badge [text]="('role.' + m.role) | t" />
            <span class="muted">{{ m.email }}</span>
          </div>
        }
      </div>

      <div class="card stack">
        <h2>{{ 'settings.language' | t }}</h2>
        <div class="field">
          <select [value]="i18n.language()" (change)="i18n.setLanguage($any($event).target.value)">
            <option value="en">English</option>
            <option value="de">Deutsch</option>
          </select>
        </div>
      </div>

      @if (isAdmin()) {
        <div class="card stack">
          <h2>{{ 'settings.administration' | t }}</h2>
          <a routerLink="/members">{{ 'nav.members' | t }}</a>
        </div>
      }
    </div>
  `
})
export class SettingsComponent {
  private auth = inject(AuthService);
  i18n = inject(I18nService);

  readonly member = this.auth.member;
  readonly isAdmin = this.auth.isAdmin;

  setLanguage(language: string): void {
    this.i18n.setLanguage(language as Language);
  }
}
