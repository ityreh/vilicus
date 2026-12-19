import { TestBed } from '@angular/core/testing';
import { I18nService } from './i18n.service';

describe('I18nService', () => {
  let service: I18nService;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({});
    service = TestBed.inject(I18nService);
  });

  afterEach(() => localStorage.clear());

  it('translates a known key in English', () => {
    service.setLanguage('en');
    expect(service.translate('login.title')).toBe('Sign in');
  });

  it('switches to German', () => {
    service.setLanguage('de');
    expect(service.translate('login.title')).toBe('Anmelden');
  });

  it('falls back to the generic error for unknown error codes', () => {
    service.setLanguage('en');
    expect(service.translate('error.SOMETHING_UNKNOWN')).toBe(service.translate('error.generic'));
  });

  it('returns the key itself for unknown non-error keys', () => {
    expect(service.translate('nope.key')).toBe('nope.key');
  });

  it('persists the chosen language', () => {
    service.setLanguage('de');
    expect(localStorage.getItem('vilicus.lang')).toBe('de');
  });
});
