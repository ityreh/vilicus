import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { TranslatePipe } from '../../pipes/translate.pipe';
import { ApiError } from '../../services/http.interceptor';
import { AUTH_PAGE_STYLES } from '../auth-page.styles';

@Component({
  selector: 'app-setup',
  standalone: true,
  imports: [FormsModule, TranslatePipe],
  template: `
    <div class="auth-page">
      <form class="card" (ngSubmit)="submit()">
        <h1>{{ 'app.name' | t }}</h1>
        <h2>{{ 'setup.title' | t }}</h2>
        <label>{{ 'setup.householdName' | t }}
          <input name="householdName" [(ngModel)]="householdName" required maxlength="120">
        </label>
        <label>{{ 'setup.displayName' | t }}
          <input name="displayName" [(ngModel)]="displayName" required maxlength="100">
        </label>
        <label>{{ 'setup.email' | t }}
          <input name="email" type="email" [(ngModel)]="email" required autocomplete="email">
        </label>
        <label>{{ 'setup.password' | t }}
          <input name="password" type="password" [(ngModel)]="password" required minlength="8" autocomplete="new-password">
        </label>
        <button type="submit" [disabled]="loading()">{{ 'setup.submit' | t }}</button>
        @if (error()) {
          <p class="error">{{ error() | t }}</p>
        }
      </form>
    </div>
  `,
  styles: [AUTH_PAGE_STYLES]
})
export class SetupComponent implements OnInit {
  private auth = inject(AuthService);
  private router = inject(Router);

  householdName = '';
  displayName = '';
  email = '';
  password = '';
  loading = signal(false);
  error = signal('');

  ngOnInit(): void {
    // also primes the CSRF cookie for the first POST
    this.auth.setupStatus().subscribe(status => {
      if (!status.needsSetup) {
        this.router.navigate(['/login']);
      }
    });
  }

  submit(): void {
    this.loading.set(true);
    this.error.set('');
    this.auth.setup({
      householdName: this.householdName,
      displayName: this.displayName,
      email: this.email,
      password: this.password
    }).subscribe({
      next: () => this.router.navigate(['/dashboard']),
      error: (err: ApiError) => {
        this.loading.set(false);
        this.error.set(err.code ? `error.${err.code}` : 'error.generic');
      }
    });
  }
}
