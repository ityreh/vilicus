import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { IdentityApiService } from '@modules/identity/services/identity-api.service';
import { TranslatePipe } from '@shared/i18n/translate.pipe';
import { ApiError } from '@shared/http/session.interceptor';

@Component({
  selector: 'app-reset',
  standalone: true,
  imports: [FormsModule, TranslatePipe],
  template: `
    <div class="auth-page">
      <form class="card auth-card" (ngSubmit)="submit()">
        <h1>{{ 'app.name' | t }}</h1>
        <label class="field">{{ 'invite.password' | t }}
          <input name="password" type="password" [(ngModel)]="password" required minlength="8" autocomplete="new-password">
        </label>
        <button type="submit" class="btn" [disabled]="loading()">{{ 'common.save' | t }}</button>
        @if (error()) {
          <p class="error">{{ error() | t }}</p>
        }
      </form>
    </div>
  `,
})
export class ResetComponent implements OnInit {
  private api = inject(IdentityApiService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);

  private token = this.route.snapshot.paramMap.get('token') ?? '';
  password = '';
  loading = signal(false);
  error = signal('');

  ngOnInit(): void {
    // primes the CSRF cookie for the first POST
    this.api.getSetupStatus().subscribe();
  }

  submit(): void {
    this.loading.set(true);
    this.error.set('');
    this.api.completePasswordReset(this.token, { password: this.password }).subscribe({
      next: () => this.router.navigate(['/login']),
      error: (err: ApiError) => {
        this.loading.set(false);
        this.error.set(err.code ? `error.${err.code}` : 'error.generic');
      }
    });
  }
}
