import { TestBed } from '@angular/core/testing';
import { provideRouter, UrlTree } from '@angular/router';
import { firstValueFrom, Observable, of, throwError } from 'rxjs';
import { authGuard } from './auth.guard';
import { AuthService } from '@modules/identity/services/auth.service';

describe('authGuard', () => {
  it('passes when a member is already known', () => {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        { provide: AuthService, useValue: { member: () => ({ id: 1 }) } }
      ]
    });
    const result = TestBed.runInInjectionContext(() => authGuard({} as any, {} as any));
    expect(result).toBe(true);
  });

  it('redirects to /setup when unauthenticated and setup is pending', async () => {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        {
          provide: AuthService,
          useValue: {
            member: () => null,
            me: () => throwError(() => new Error('401')),
            setupStatus: () => of({ needsSetup: true })
          }
        }
      ]
    });
    const result = TestBed.runInInjectionContext(() => authGuard({} as any, {} as any));
    const tree = await firstValueFrom(result as Observable<UrlTree>);
    expect(tree.toString()).toBe('/setup');
  });

  it('redirects to /login when unauthenticated and setup is done', async () => {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        {
          provide: AuthService,
          useValue: {
            member: () => null,
            me: () => throwError(() => new Error('401')),
            setupStatus: () => of({ needsSetup: false })
          }
        }
      ]
    });
    const result = TestBed.runInInjectionContext(() => authGuard({} as any, {} as any));
    const tree = await firstValueFrom(result as Observable<UrlTree>);
    expect(tree.toString()).toBe('/login');
  });
});
