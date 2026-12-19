import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  InviteAcceptRequest,
  InviteCreated,
  InviteInfo,
  LoginRequest,
  MemberDto,
  ResetPasswordResponse,
  SetupRequest,
  SetupStatus
} from '@shared/models';

/** Identity endpoints: setup, session, invites, members. */
@Injectable({ providedIn: 'root' })
export class IdentityApiService {
  private http = inject(HttpClient);
  private apiUrl = '/api';

  // ==================== Setup ====================
  getSetupStatus(): Observable<SetupStatus> {
    return this.http.get<SetupStatus>(`${this.apiUrl}/setup/status`);
  }

  setup(request: SetupRequest): Observable<MemberDto> {
    return this.http.post<MemberDto>(`${this.apiUrl}/setup`, request);
  }

  // ==================== Session ====================
  login(request: LoginRequest): Observable<MemberDto> {
    return this.http.post<MemberDto>(`${this.apiUrl}/auth/login`, request);
  }

  logout(): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}/auth/logout`, {});
  }

  me(): Observable<MemberDto> {
    return this.http.get<MemberDto>(`${this.apiUrl}/auth/me`);
  }

  completePasswordReset(token: string, request: { password: string }): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}/auth/password-reset/${token}`, request);
  }

  // ==================== Invites ====================
  inviteInfo(token: string): Observable<InviteInfo> {
    return this.http.get<InviteInfo>(`${this.apiUrl}/invites/${token}`);
  }

  acceptInvite(token: string, request: InviteAcceptRequest): Observable<MemberDto> {
    return this.http.post<MemberDto>(`${this.apiUrl}/invites/${token}/accept`, request);
  }

  createInvite(request: { email: string; role: string }): Observable<InviteCreated> {
    return this.http.post<InviteCreated>(`${this.apiUrl}/invites`, request);
  }

  // ==================== Members ====================
  listMembers(): Observable<MemberDto[]> {
    return this.http.get<MemberDto[]>(`${this.apiUrl}/members`);
  }

  updateMember(id: number,
                request: { role?: string; enabled?: boolean; modules?: Record<string, boolean> }): Observable<MemberDto> {
    return this.http.patch<MemberDto>(`${this.apiUrl}/members/${id}`, request);
  }

  resetMemberPassword(id: number): Observable<ResetPasswordResponse> {
    return this.http.post<ResetPasswordResponse>(`${this.apiUrl}/members/${id}/reset-password`, {});
  }
}
