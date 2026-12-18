import { expect, test } from '@playwright/test';
import { ensureAdminSession } from './helpers';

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
