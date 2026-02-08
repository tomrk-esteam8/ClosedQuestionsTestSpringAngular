import { test, expect, APIRequestContext } from '@playwright/test';
import { Buffer } from 'buffer';

test('student can login, submit, and see results', async ({ page, request }) => {
  const apiBaseUrl = process.env.API_BASE_URL ?? 'http://localhost:8080';
  const stamp = Date.now();
  const passCode = `pw-${stamp}`;
  const testName = `E2E Student ${stamp}`;
  const adminToken = await loginAdmin(request, apiBaseUrl);
  const testId = await createTest(request, apiBaseUrl, adminToken, {
    name: testName,
    passCode,
    email: 'teacher@example.com'
  });

  try {
    await createQuestion(request, apiBaseUrl, adminToken, testId);

    await page.goto('/');

    await page.getByTestId('student-test-password').fill(passCode);
    await page.getByTestId('student-class-name').fill('3A');
    await page.getByTestId('student-first-name').fill('Jane');
    await page.getByTestId('student-last-name').fill('Doe');
    await page.getByTestId('student-email').fill('jane@example.com');
    await page.getByTestId('student-start').click();

    await expect(page).toHaveURL(/\/test$/);
    await expect(page.getByText(testName)).toBeVisible();

    await page.locator('input[type="checkbox"]').first().check();
    await page.getByTestId('student-submit-test').click();

    await expect(page).toHaveURL(/\/result$/);
    await expect(page.getByTestId('result-title')).toBeVisible();
    await expect(page.getByTestId('result-score')).toContainText('Score:');
  } finally {
    await deleteTest(request, apiBaseUrl, adminToken, testId);
  }
});

async function loginAdmin(request: APIRequestContext, apiBaseUrl: string): Promise<string> {
  const response = await request.post(`${apiBaseUrl}/api/admin/login`, {
    data: { username: 'admin', password: 'admin' }
  });
  expect(response.ok()).toBeTruthy();
  const body = await response.json();
  return body.token as string;
}

async function createTest(
  request: APIRequestContext,
  apiBaseUrl: string,
  token: string,
  payload: { name: string; passCode: string; email: string }
): Promise<number> {
  const response = await request.post(`${apiBaseUrl}/api/admin/tests`, {
    data: payload,
    headers: { 'X-Admin-Token': token }
  });
  expect(response.ok()).toBeTruthy();
  const body = await response.json();
  return body.id as number;
}

async function createQuestion(
  request: APIRequestContext,
  apiBaseUrl: string,
  token: string,
  testId: number
): Promise<void> {
  const payload = {
    text: 'What is 2 + 2?',
    correctCount: 1,
    options: [
      { text: '4', correct: true },
      { text: '5', correct: false }
    ]
  };
  const response = await request.post(`${apiBaseUrl}/api/admin/tests/${testId}/questions`, {
    headers: { 'X-Admin-Token': token },
    multipart: {
      payload: {
        name: 'payload.json',
        mimeType: 'application/json',
        buffer: Buffer.from(JSON.stringify(payload))
      }
    }
  });
  expect(response.ok()).toBeTruthy();
}

async function deleteTest(
  request: APIRequestContext,
  apiBaseUrl: string,
  token: string,
  testId: number
): Promise<void> {
  await request.delete(`${apiBaseUrl}/api/admin/tests/${testId}`, {
    headers: { 'X-Admin-Token': token }
  });
}
