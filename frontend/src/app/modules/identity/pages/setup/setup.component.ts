import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '@modules/identity/services/auth.service';
import { TranslatePipe } from '@shared/i18n/translate.pipe';
import { ApiError } from '@shared/http/session.interceptor';

@Component({
  selector: 'app-setup',
  standalone: true,
  imports: [FormsModule, TranslatePipe],
  template: `
    <div class="auth-page">
      <form class="card auth-card" (ngSubmit)="submit()">
        <h1>{{ 'app.name' | t }}</h1>
        <h2>{{ 'setup.title' | t }}</h2>
        <label class="field">{{ 'setup.householdName' | t }}
          <input name="householdName" [(ngModel)]="householdName" required maxlength="120">
        </label>
        <label class="field">{{ 'setup.displayName' | t }}
          <input name="displayName" [(ngModel)]="displayName" required maxlength="100">
        </label>
        <label class="field">{{ 'setup.email' | t }}
          <input name="email" type="email" [(ngModel)]="email" required autocomplete="email">
        </label>
        <label class="field">{{ 'setup.password' | t }}
          <input name="password" type="password" [(ngModel)]="password" required minlength="8" autocomplete="new-password">
        </label>
        <button type="submit" class="btn" [disabled]="loading()">{{ 'setup.submit' | t }}</button>
        @if (error()) {
          <p class="error">{{ error() | t }}</p>
        }
      </form>
    </div>
  `,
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
