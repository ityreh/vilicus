import { computed, inject, Injectable, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { ApiService } from './api.service';
import { InviteAcceptRequest, InviteInfo, MemberDto, SetupRequest, SetupStatus } from '../models';

/**
 * Session-based authentication state. The backend owns the session cookie;
 * this service only caches who the current member is.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private api = inject(ApiService);

  readonly member = signal<MemberDto | null>(null);
  readonly isAdmin = computed(() => this.member()?.role === 'ADMIN');

  me(): Observable<MemberDto> {
    return this.api.me().pipe(tap(member => this.member.set(member)));
  }

  login(email: string, password: string): Observable<MemberDto> {
    return this.api.login({ email, password }).pipe(tap(member => this.member.set(member)));
  }

  logout(): Observable<void> {
    return this.api.logout().pipe(tap(() => this.member.set(null)));
  }

  setupStatus(): Observable<SetupStatus> {
    return this.api.getSetupStatus();
  }

  setup(request: SetupRequest): Observable<MemberDto> {
    return this.api.setup(request).pipe(tap(member => this.member.set(member)));
  }

  inviteInfo(token: string): Observable<InviteInfo> {
    return this.api.inviteInfo(token);
  }

  acceptInvite(token: string, request: InviteAcceptRequest): Observable<MemberDto> {
    return this.api.acceptInvite(token, request).pipe(tap(member => this.member.set(member)));
  }
}
