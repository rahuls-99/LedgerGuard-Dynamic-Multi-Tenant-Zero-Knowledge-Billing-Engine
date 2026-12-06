
import { test, expect, type Page } from '@playwright/test';

const user = {
  userId: 'responsive-test-user',
  orgId: 'org-test',
  role: 'ADMIN',
};

const protectedRoutes = [
  '/dashboard',
  '/ledger',
  '/analytics',
  '/settings/security',
];

const publicRoutes = ['/login', '/forbidden'];

const viewports = [
  { width: 320, height: 568 },
  { width: 360, height: 740 },
  { width: 390, height: 844 },
  { width: 414, height: 896 },
  { width: 768, height: 1024 },
  { width: 820, height: 1180 },
  { width: 1024, height: 768 },
  { width: 1280, height: 800 },
  { width: 1440, height: 900 },
  { width: 1920, height: 1080 },
  { width: 844, height: 390 },
];

async function prepareAuthenticatedPage(page: Page) {
  const payload = Buffer.from(
    JSON.stringify({
      exp: Math.floor(Date.now() / 1000) + 3600,
    }),
  ).toString('base64url');

  const token = `eyJhbGciOiJub25lIn0.${payload}.test-signature`;

  await page.addInitScript(
    ({ savedToken, savedUser }) => {
      localStorage.setItem('token', savedToken);
      localStorage.setItem('user', JSON.stringify(savedUser));
    },
    {
      savedToken: token,
      savedUser: user,
    },
  );

  await page.route('**/real-auth/me', async (route) => {
    await route.fulfill({
      status: 200,
      contentType: 'application/json',
      body: JSON.stringify(user),
    });
  });
}

async function expectNoHorizontalPageOverflow(page: Page) {
  const dimensions = await page.evaluate(() => ({
    viewportWidth: document.documentElement.clientWidth,
    documentWidth: document.documentElement.scrollWidth,
    bodyWidth: document.body.scrollWidth,
  }));

  expect(
    dimensions.documentWidth,
    `Document overflows viewport: ${JSON.stringify(dimensions)}`,
  ).toBeLessThanOrEqual(dimensions.viewportWidth);

  expect(
    dimensions.bodyWidth,
    `Body overflows viewport: ${JSON.stringify(dimensions)}`,
  ).toBeLessThanOrEqual(dimensions.viewportWidth);
}

for (const route of [...publicRoutes, ...protectedRoutes]) {
  test.describe(`Responsive layout: ${route}`, () => {
    for (const viewport of viewports) {
      test(`${viewport.width}x${viewport.height} has no horizontal page overflow`, async ({
        page,
      }) => {
        await page.setViewportSize(viewport);

        if (protectedRoutes.includes(route)) {
          await prepareAuthenticatedPage(page);
        }

        await page.goto(route);
        await page.locator('body').waitFor();

        await expect(page).toHaveURL(
          new RegExp(`${route.replace('/', '\\/')}$`),
        );

        await expectNoHorizontalPageOverflow(page);
      });
    }
  });
}

test.describe('Responsive accessibility basics', () => {
  test('visible interactive controls have at least 24x24 CSS pixels', async ({
    page,
  }) => {
    await prepareAuthenticatedPage(page);
    await page.setViewportSize({ width: 390, height: 844 });
    await page.goto('/dashboard');

    const undersizedControls = await page.locator(
      'button:visible, input:visible, select:visible, textarea:visible, a:visible, [role="button"]:visible',
    ).evaluateAll((elements) =>
      elements
        .map((element) => {
          const rect = element.getBoundingClientRect();

          return {
            element: element.tagName,
            text: element.textContent?.trim().slice(0, 50) ?? '',
            width: Math.round(rect.width),
            height: Math.round(rect.height),
          };
        })
        .filter((item) => item.width < 24 || item.height < 24),
    );

    expect(
      undersizedControls,
      `Interactive controls smaller than 24x24: ${JSON.stringify(undersizedControls)}`,
    ).toEqual([]);
  });

  test('keyboard focus is visible on the dashboard', async ({ page }) => {
    await prepareAuthenticatedPage(page);
    await page.setViewportSize({ width: 1280, height: 800 });
    await page.goto('/dashboard');

    const controls = page.locator(
      'button:visible, a:visible, input:visible, select:visible, textarea:visible',
    );

    await expect(controls.first()).toBeVisible();
    await controls.first().focus();
    await page.keyboard.press('Tab');

    const focusedElement = await page.evaluate(() => {
      const element = document.activeElement;

      if (!element) return null;

      const style = window.getComputedStyle(element);

      return {
        isInteractive: element.matches(
          'button, a, input, select, textarea, [tabindex]:not([tabindex="-1"])',
        ),
        outlineStyle: style.outlineStyle,
        outlineWidth: style.outlineWidth,
      };
    });

    expect(focusedElement).not.toBeNull();
    expect(focusedElement?.isInteractive).toBe(true);
    expect(focusedElement?.outlineStyle).not.toBe('none');
    expect(parseFloat(focusedElement?.outlineWidth ?? '0')).toBeGreaterThan(0);
  });

  test('reduced-motion preference is detected and respected', async ({
    page,
  }) => {
    await page.emulateMedia({ reducedMotion: 'reduce' });
    await page.goto('/login');

    const result = await page.evaluate(() => ({
      preference: window.matchMedia('(prefers-reduced-motion: reduce)').matches,
      scrollBehavior: window.getComputedStyle(
        document.documentElement,
      ).scrollBehavior,
    }));

    expect(result.preference).toBe(true);
    expect(result.scrollBehavior).toBe('auto');
  });

  test('forced-colors preference is detected', async ({ page }) => {
    await page.emulateMedia({ forcedColors: 'active' });
    await page.goto('/login');

    const forcedColorsActive = await page.evaluate(() =>
      window.matchMedia('(forced-colors: active)').matches,
    );

    expect(forcedColorsActive).toBe(true);
  });
});
