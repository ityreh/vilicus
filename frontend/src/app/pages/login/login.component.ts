import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { TranslatePipe } from '../../pipes/translate.pipe';
import { ApiError } from '../../services/http.interceptor';
import { AUTH_PAGE_STYLES } from '../auth-page.styles';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule, RouterLink, TranslatePipe],
  template: `
    <div class="auth-page">
      <form class="card" (ngSubmit)="submit()">
        <h1>{{ 'app.name' | t }}</h1>
        <h2>{{ 'login.title' | t }}</h2>
        <label>{{ 'login.email' | t }}
          <input name="email" type="email" [(ngModel)]="email" required autocomplete="email">
        </label>
        <label>{{ 'login.password' | t }}
          <input name="password" type="password" [(ngModel)]="password" required autocomplete="current-password">
        </label>
        <button type="submit" [disabled]="loading()">{{ 'login.submit' | t }}</button>
        @if (error()) {
          <p class="error">{{ error() | t }}</p>
        }
        <a routerLink="/setup">{{ 'login.setupLink' | t }}</a>
      </form>
    </div>
  `,
  styles: [AUTH_PAGE_STYLES]
})
export class LoginComponent implements OnInit {
  private auth = inject(AuthService);
  private router = inject(Router);

  email = '';
  password = '';
  loading = signal(false);
  error = signal('');

  ngOnInit(): void {
    // also primes the CSRF cookie for the first POST
    this.auth.setupStatus().subscribe(status => {
      if (status.needsSetup) {
        this.router.navigate(['/setup']);
      }
    });
  }

  submit(): void {
    this.loading.set(true);
    this.error.set('');
    this.auth.login(this.email, this.password).subscribe({
      next: () => this.router.navigate(['/dashboard']),
      error: (err: ApiError) => {
        this.loading.set(false);
        this.error.set(err.code ? `error.${err.code}` : 'error.generic');
      }
    });
  }
}
