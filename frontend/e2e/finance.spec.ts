import { expect, test } from '@playwright/test';
import { ensureAdminSession } from './helpers';

test('admin sets a budget limit and sees it applied', async ({ page }) => {
  await ensureAdminSession(page);
  await page.goto('/budgets');

  await page.locator('.new-budget select').selectOption({ index: 1 });
  await page.locator('.new-budget input[type=number]').fill('100');
  await page.locator('.new-budget button').click();

  const firstRow = page.locator('table tbody tr').first();
  await expect(firstRow).toBeVisible();
  await expect(firstRow.locator('input[type=number]')).toHaveValue(/100/);
});

test('navigation reaches budgets and bills', async ({ page }) => {
  await ensureAdminSession(page);
  await page.goto('/bills');
  await expect(page.getByRole('heading', { name: 'Bills' })).toBeVisible();
  await page.goto('/budgets');
  await expect(page.getByRole('heading', { name: 'Budgets' })).toBeVisible();
});

test('admin adds a debt and sees it in planning', async ({ page }) => {
  await ensureAdminSession(page);
  await page.goto('/planning');

  const debtForm = page.locator('.form').last();
  await debtForm.getByPlaceholder('Name').fill('E2E Loan');
  await debtForm.getByPlaceholder('Principal').fill('1000');
  await debtForm.getByPlaceholder('Monthly payment').fill('100');
  await debtForm.getByRole('button', { name: 'Add debt' }).click();

  await expect(page.getByText('E2E Loan').first()).toBeVisible();
  await expect(page.getByText('Liabilities')).toBeVisible();
});
