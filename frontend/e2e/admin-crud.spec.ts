import { test, expect } from '@playwright/test';

test('admin can create, update, and delete a test', async ({ page }) => {
  const stamp = Date.now();
  const passCode = `pw-${stamp}`;
  const name = `E2E Test ${stamp}`;
  const updatedName = `E2E Test Updated ${stamp}`;

  await page.goto('/admin');

  await page.getByTestId('admin-username').fill('admin');
  await page.getByTestId('admin-password').fill('admin');
  await page.getByTestId('admin-login').click();

  await expect(page.getByText('Manage tests and results')).toBeVisible();

  await page.getByTestId('admin-create-test-name').fill(name);
  await page.getByTestId('admin-create-test-passcode').fill(passCode);
  await page.getByTestId('admin-create-test-email').fill('e2e@example.com');
  await page.getByTestId('admin-create-test-submit').click();

  const row = page.getByTestId(`test-row-${passCode}`);
  await expect(row).toBeVisible();

  await row.click();
  await page.getByTestId('admin-edit-test-name').fill(updatedName);
  await page.getByTestId('admin-edit-test-submit').click();

  await expect(page.getByTestId(`test-row-${passCode}`)).toContainText(updatedName);

  await page.getByTestId(`test-delete-${passCode}`).click();
  await expect(page.getByTestId(`test-row-${passCode}`)).toBeHidden();
});
