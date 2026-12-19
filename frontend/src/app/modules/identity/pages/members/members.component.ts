import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { IdentityApiService } from '@modules/identity/services/identity-api.service';
import { TranslatePipe } from '@shared/i18n/translate.pipe';
import { MemberDto, Role } from '@shared/models';

@Component({
  selector: 'app-members',
  standalone: true,
  imports: [FormsModule, TranslatePipe],
  template: `
    <div class="page">
      <h1>{{ 'members.title' | t }}</h1>

      <table class="table">
        <thead>
          <tr>
            <th>{{ 'members.email' | t }}</th>
            <th>Name</th>
            <th>{{ 'members.role' | t }}</th>
            <th>{{ 'members.status' | t }}</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          @for (member of members(); track member.id) {
            <tr>
              <td>{{ member.email }}</td>
              <td>{{ member.displayName }}</td>
              <td>{{ 'role.' + member.role | t }}</td>
              <td>{{ (member.enabled ? 'members.enabled' : 'members.disabled') | t }}</td>
              <td><button class="btn" (click)="resetPassword(member.id)">{{ 'members.reset' | t }}</button></td>
            </tr>
          }
        </tbody>
      </table>

      @if (resetLink()) {
        <p class="link">{{ 'members.resetLink' | t }}: <code>{{ resetLink() }}</code></p>
      }

      <h2>{{ 'members.inviteTitle' | t }}</h2>
      <form (ngSubmit)="createInvite()" class="invite-form">
        <input class="input" name="inviteEmail" type="email" [(ngModel)]="inviteEmail"
               [placeholder]="'members.email' | t" required>
        <select class="input" name="inviteRole" [(ngModel)]="inviteRole">
          <option value="ADULT">{{ 'role.ADULT' | t }}</option>
          <option value="CHILD">{{ 'role.CHILD' | t }}</option>
          <option value="ADMIN">{{ 'role.ADMIN' | t }}</option>
        </select>
        <button class="btn" type="submit">{{ 'members.createInvite' | t }}</button>
      </form>
      @if (inviteLink()) {
        <p class="link">{{ 'members.inviteLink' | t }}: <code>{{ inviteLink() }}</code></p>
      }
    </div>
  `,
  styles: [`
    .link code { word-break: break-all; color: var(--success); }
`]
})
export class MembersComponent implements OnInit {
  private api = inject(IdentityApiService);

  members = signal<MemberDto[]>([]);
  inviteEmail = '';
  inviteRole: Role = 'ADULT';
  inviteLink = signal<string | null>(null);
  resetLink = signal<string | null>(null);

  ngOnInit(): void {
    this.reload();
  }

  reload(): void {
    this.api.listMembers().subscribe(members => this.members.set(members));
  }

  createInvite(): void {
    this.api.createInvite({ email: this.inviteEmail, role: this.inviteRole }).subscribe(created => {
      this.inviteLink.set(`${location.origin}/invite/${created.token}`);
      this.inviteEmail = '';
    });
  }

  resetPassword(memberId: number): void {
    this.api.resetMemberPassword(memberId).subscribe(reset => {
      this.resetLink.set(`${location.origin}/reset/${reset.token}`);
    });
  }
}
