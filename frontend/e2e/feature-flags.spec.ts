import { test, expect } from '@playwright/test';

test('backend returns all demo users', async ({ request }) => {
  const response = await request.get('http://127.0.0.1:8080/api/v1/users');
  expect(response.ok()).toBeTruthy();
  const users = await response.json();
  expect(users.map((user: { id: string }) => user.id)).toEqual(expect.arrayContaining(['A', 'B', 'C', 'D']));
});

test('UI loads User A and evaluates SWIFT', async ({ page }) => {
  const consoleErrors: string[] = [];
  page.on('console', message => { if (message.type() === 'error') consoleErrors.push(message.text()); });

  await page.goto('/');
  await expect(page.getByLabel('Demo user')).toBeVisible();
  await expect(page.getByLabel('Demo user')).toContainText('User A');
  await expect(page.getByText('1 enabled')).toBeVisible();
  await expect(page.locator('strong').filter({ hasText: 'SWIFT' })).toBeVisible();
  await expect(page.getByRole('button', { name: 'Issue LC' })).toBeEnabled();
  expect(consoleErrors).toEqual([]);
});

test('UI changes feature availability for User B', async ({ page }) => {
  await page.goto('/');
  await page.getByLabel('Demo user').selectOption('B');
  await expect(page.getByText('1 enabled')).toBeVisible();
  await expect(page.getByRole('button', { name: 'Issue LC' })).toBeDisabled();
  await expect(page.getByRole('button', { name: 'Check 1' })).toBeEnabled();
});
