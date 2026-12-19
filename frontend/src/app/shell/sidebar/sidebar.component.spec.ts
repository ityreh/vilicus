import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { SidebarComponent } from './sidebar.component';
import { AuthService } from '@modules/identity/services/auth.service';
import { MemberDto } from '@shared/models';

describe('SidebarComponent', () => {
  let component: SidebarComponent;

  const member = (role: MemberDto['role']): MemberDto => ({
    id: 1, email: 'a@example.org', displayName: 'A', role, enabled: true, modules: {}
  });

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SidebarComponent],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])]
    }).compileComponents();
    component = TestBed.createComponent(SidebarComponent).componentInstance;
  });

  const routes = () =>
    component.groups()
      .flatMap(group => group.items)
      .filter(item => !item.disabled)
      .map(item => item.route);

  it('gives an admin every page including members', () => {
    TestBed.inject(AuthService).member.set(member('ADMIN'));
    expect(routes()).toContain('/members');
    expect(routes()).toContain('/planning');
  });

  it('hides members from an adult but keeps planning', () => {
    TestBed.inject(AuthService).member.set(member('ADULT'));
    expect(routes()).not.toContain('/members');
    expect(routes()).toContain('/planning');
  });

  it('hides members and planning from a child', () => {
    TestBed.inject(AuthService).member.set(member('CHILD'));
    expect(routes()).not.toContain('/members');
    expect(routes()).not.toContain('/planning');
    expect(routes()).toContain('/dashboard');
  });

  it('keeps placeholders for future modules', () => {
    const disabled = component.groups()
      .flatMap(group => group.items)
      .filter(item => item.disabled);
    expect(disabled.length).toBeGreaterThan(0);
  });
});
