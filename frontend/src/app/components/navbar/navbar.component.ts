import { Component, computed, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { I18nService, Language } from '../../services/i18n.service';
import { TranslatePipe } from '../../pipes/translate.pipe';

/**
 * Navbar component - top bar with logo, account selector, member info,
 * language switcher and logout.
 */
@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [CommonModule, FormsModule, TranslatePipe],
  templateUrl: './navbar.component.html',
  styleUrls: ['./navbar.component.css']
})
export class NavbarComponent {
  private auth = inject(AuthService);
  private router = inject(Router);
  i18n = inject(I18nService);

  readonly member = this.auth.member;
  readonly userName = computed(() => this.member()?.displayName ?? '');
  readonly userInitials = computed(() => {
    const parts = this.userName().trim().split(/\s+/).filter(Boolean);
    return parts.map(part => part[0]).join('').slice(0, 2).toUpperCase() || '?';
  });

  languages: Language[] = ['en', 'de'];

  selectedAccount = 'Checking';
  accounts = [
    { id: 1, name: 'Checking' },
    { id: 2, name: 'Savings' }
  ];

  onAccountChange(account: string) {
    this.selectedAccount = account;
  }

  setLanguage(language: string) {
    this.i18n.setLanguage(language as Language);
  }

  toggleSidebar() {
    // sidebar drawer toggle lands with the shell rework in spec 005
  }

  logout() {
    this.auth.logout().subscribe({
      next: () => this.router.navigate(['/login']),
      error: () => this.router.navigate(['/login'])
    });
  }
}
