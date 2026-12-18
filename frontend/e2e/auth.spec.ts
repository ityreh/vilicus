import { expect, Page, test } from '@playwright/test';

const ADMIN = { email: 'admin@e2e.local', password: 'E2ePassword123!' };
const BACKEND = 'http://localhost:8080/api';

/**
 * Idempotent entry: the first ever run performs the setup wizard, every later
 * run logs the admin in. Requires the backend and Postgres to be running.
 */
async function ensureAdminSession(page: Page): Promise<void> {
  const status = await page.request.get(`${BACKEND}/setup/status`);
  const { needsSetup } = await status.json();

  if (needsSetup) {
    await page.goto('/setup');
    await page.getByLabel('Household name').fill('E2E Household');
    await page.getByLabel('Your name').fill('E2E Admin');
    await page.getByLabel('Email').fill(ADMIN.email);
    await page.getByLabel('Password (at least 8 characters)').fill(ADMIN.password);
    await page.getByRole('button', { name: 'Create household' }).click();
  } else {
    await page.goto('/login');
    await page.getByLabel('Email').fill(ADMIN.email);
    await page.getByLabel('Password').fill(ADMIN.password);
    await page.getByRole('button', { name: 'Sign in' }).click();
  }
  await expect(page).toHaveURL(/dashboard/);
}

test('admin sets up the household or logs in', async ({ page }) => {
  await ensureAdminSession(page);
  await expect(page.locator('.user-name')).toHaveText('E2E Admin');
});

test('admin invites a member who accepts the invite', async ({ page, browser }) => {
  await ensureAdminSession(page);
  await page.goto('/members');

  const inviteEmail = `kid-${Date.now()}@example.org`;
  await page.getByPlaceholder('Email').fill(inviteEmail);
  await page.getByRole('button', { name: 'Create invite' }).click();

  const inviteLink = await page.locator('code').first().innerText();
  expect(inviteLink).toContain('/invite/');

  const inviteeContext = await browser.newContext({ locale: 'en-US' });
  const invitee = await inviteeContext.newPage();
  await invitee.goto(inviteLink);
  await expect(invitee.getByText(inviteEmail)).toBeVisible();
  await invitee.getByLabel('Your name').fill('E2E Kid');
  await invitee.getByLabel('Choose a password').fill('Kidpass123');
  await invitee.getByRole('button', { name: 'Join the household' }).click();
  await expect(invitee).toHaveURL(/dashboard/);
  await expect(invitee.locator('.user-name')).toHaveText('E2E Kid');
  await inviteeContext.close();
});

test('logout ends the session and guards redirect', async ({ page }) => {
  await ensureAdminSession(page);
  await page.locator('.logout-btn').click();
  await expect(page).toHaveURL(/login/);

  await page.goto('/dashboard');
  await expect(page).toHaveURL(/login/);
});

test('language can be switched to German', async ({ page }) => {
  await ensureAdminSession(page);
  await page.locator('.lang-select').selectOption('de');
  await page.locator('.logout-btn').click();
  await expect(page.getByRole('heading', { name: 'Anmelden' })).toBeVisible();
});
