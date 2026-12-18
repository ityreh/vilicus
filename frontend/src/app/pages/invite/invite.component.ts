import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { TranslatePipe } from '../../pipes/translate.pipe';
import { ApiError } from '../../services/http.interceptor';
import { InviteInfo } from '../../models';
import { AUTH_PAGE_STYLES } from '../auth-page.styles';

@Component({
  selector: 'app-invite',
  standalone: true,
  imports: [FormsModule, TranslatePipe],
  template: `
    <div class="auth-page">
      <form class="card" (ngSubmit)="submit()">
        <h1>{{ 'app.name' | t }}</h1>
        @if (info(); as invite) {
          <h2>{{ 'invite.title' | t }}</h2>
          <p class="hint">{{ 'invite.for' | t }}: <strong>{{ invite.email }}</strong> ({{ 'role.' + invite.role | t }})</p>
          <label>{{ 'invite.displayName' | t }}
            <input name="displayName" [(ngModel)]="displayName" required maxlength="100">
          </label>
          <label>{{ 'invite.password' | t }}
            <input name="password" type="password" [(ngModel)]="password" required minlength="8" autocomplete="new-password">
          </label>
          <button type="submit" [disabled]="loading()">{{ 'invite.submit' | t }}</button>
        } @else if (invalid()) {
          <p class="error">{{ 'invite.invalid' | t }}</p>
        } @else {
          <p>{{ 'common.loading' | t }}</p>
        }
        @if (error()) {
          <p class="error">{{ error() | t }}</p>
        }
      </form>
    </div>
  `,
  styles: [AUTH_PAGE_STYLES]
})
export class InviteComponent implements OnInit {
  private auth = inject(AuthService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);

  private token = this.route.snapshot.paramMap.get('token') ?? '';
  info = signal<InviteInfo | null>(null);
  invalid = signal(false);
  loading = signal(false);
  error = signal('');
  displayName = '';
  password = '';

  ngOnInit(): void {
    this.auth.inviteInfo(this.token).subscribe({
      next: info => this.info.set(info),
      error: () => this.invalid.set(true)
    });
  }

  submit(): void {
    this.loading.set(true);
    this.error.set('');
    this.auth.acceptInvite(this.token, { displayName: this.displayName, password: this.password }).subscribe({
      next: () => this.router.navigate(['/dashboard']),
      error: (err: ApiError) => {
        this.loading.set(false);
        if (err.code === 'INVITE_INVALID') {
          this.invalid.set(true);
        } else {
          this.error.set(err.code ? `error.${err.code}` : 'error.generic');
        }
      }
    });
  }
}
