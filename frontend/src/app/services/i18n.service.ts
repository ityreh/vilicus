import { Injectable, signal } from '@angular/core';

export type Language = 'en' | 'de';

const EN: Record<string, string> = {
  'app.name': 'Vilicus',
  'common.loading': 'Loading...',
  'common.error': 'Something went wrong',
  'common.language': 'Language',
  'common.cancel': 'Cancel',
  'common.save': 'Save',
  'error.AUTH_INVALID_CREDENTIALS': 'Wrong email or password',
  'error.AUTH_ACCOUNT_LOCKED': 'Account locked - try again later',
  'error.INVITE_INVALID': 'This invite is invalid or has expired',
  'error.RESET_TOKEN_INVALID': 'This reset link is invalid or has expired',
  'error.VALIDATION_FAILED': 'Please check your input',
  'error.generic': 'Something went wrong',
  'nav.logout': 'Logout',
  'nav.members': 'Members',
  'login.title': 'Sign in',
  'login.email': 'Email',
  'login.password': 'Password',
  'login.submit': 'Sign in',
  'login.setupLink': 'First run? Set up the household',
  'setup.title': 'Set up your household',
  'setup.householdName': 'Household name',
  'setup.displayName': 'Your name',
  'setup.email': 'Email',
  'setup.password': 'Password (at least 8 characters)',
  'setup.submit': 'Create household',
  'invite.title': 'You have been invited',
  'invite.for': 'Invite for',
  'invite.displayName': 'Your name',
  'invite.password': 'Choose a password',
  'invite.submit': 'Join the household',
  'invite.invalid': 'This invite is invalid or has expired',
  'members.title': 'Members',
  'members.inviteTitle': 'Invite a member',
  'members.email': 'Email',
  'members.role': 'Role',
  'members.createInvite': 'Create invite',
  'members.inviteLink': 'Invite link - share it with the member',
  'members.reset': 'Reset password',
  'members.resetLink': 'Reset link - hand it to the member',
  'members.status': 'Status',
  'members.enabled': 'enabled',
  'members.disabled': 'disabled',
  'role.ADMIN': 'Admin',
  'role.ADULT': 'Adult',
  'role.CHILD': 'Child'
};

const DE: Record<string, string> = {
  'app.name': 'Vilicus',
  'common.loading': 'Lädt...',
  'common.error': 'Etwas ist schiefgelaufen',
  'common.language': 'Sprache',
  'common.cancel': 'Abbrechen',
  'common.save': 'Speichern',
  'error.AUTH_INVALID_CREDENTIALS': 'E-Mail oder Passwort falsch',
  'error.AUTH_ACCOUNT_LOCKED': 'Konto gesperrt - bitte später erneut versuchen',
  'error.INVITE_INVALID': 'Diese Einladung ist ungültig oder abgelaufen',
  'error.RESET_TOKEN_INVALID': 'Dieser Link ist ungültig oder abgelaufen',
  'error.VALIDATION_FAILED': 'Bitte Eingaben prüfen',
  'error.generic': 'Etwas ist schiefgelaufen',
  'nav.logout': 'Abmelden',
  'nav.members': 'Mitglieder',
  'login.title': 'Anmelden',
  'login.email': 'E-Mail',
  'login.password': 'Passwort',
  'login.submit': 'Anmelden',
  'login.setupLink': 'Erster Start? Haushalt einrichten',
  'setup.title': 'Haushalt einrichten',
  'setup.householdName': 'Name des Haushalts',
  'setup.displayName': 'Dein Name',
  'setup.email': 'E-Mail',
  'setup.password': 'Passwort (mindestens 8 Zeichen)',
  'setup.submit': 'Haushalt erstellen',
  'invite.title': 'Du wurdest eingeladen',
  'invite.for': 'Einladung für',
  'invite.displayName': 'Dein Name',
  'invite.password': 'Wähle ein Passwort',
  'invite.submit': 'Haushalt beitreten',
  'invite.invalid': 'Diese Einladung ist ungültig oder abgelaufen',
  'members.title': 'Mitglieder',
  'members.inviteTitle': 'Mitglied einladen',
  'members.email': 'E-Mail',
  'members.role': 'Rolle',
  'members.createInvite': 'Einladung erstellen',
  'members.inviteLink': 'Einladungslink - an das Mitglied weitergeben',
  'members.reset': 'Passwort zurücksetzen',
  'members.resetLink': 'Reset-Link - an das Mitglied weitergeben',
  'members.status': 'Status',
  'members.enabled': 'aktiv',
  'members.disabled': 'deaktiviert',
  'role.ADMIN': 'Admin',
  'role.ADULT': 'Erwachsener',
  'role.CHILD': 'Kind'
};

const DICTIONARIES: Record<Language, Record<string, string>> = { en: EN, de: DE };

function detectLanguage(): Language {
  const stored = localStorage.getItem('vilicus.lang');
  if (stored === 'en' || stored === 'de') {
    return stored;
  }
  return navigator.language?.toLowerCase().startsWith('de') ? 'de' : 'en';
}

/** Tiny runtime i18n: de/en dictionaries, language persisted locally. */
@Injectable({ providedIn: 'root' })
export class I18nService {
  readonly language = signal<Language>(detectLanguage());

  setLanguage(language: Language): void {
    this.language.set(language);
    localStorage.setItem('vilicus.lang', language);
  }

  translate(key: string): string {
    const dictionary = DICTIONARIES[this.language()];
    const value = dictionary[key];
    if (value !== undefined) {
      return value;
    }
    return key.startsWith('error.') ? dictionary['error.generic'] : key;
  }
}
