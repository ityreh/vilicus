import { expect, Page } from '@playwright/test';

export const ADMIN = { email: 'admin@e2e.local', password: 'E2ePassword123!' };
export const BACKEND = 'http://localhost:8080/api';

/**
 * Idempotent entry: the first ever run performs the setup wizard, every later
 * run logs the admin in. Requires the backend and Postgres to be running.
 */
export async function ensureAdminSession(page: Page): Promise<void> {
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
