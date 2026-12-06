# LedgerGuard Accessibility Report

**Last updated:** Day 21
**Owner:** Rachana

## 1. Purpose

This report records the frontend accessibility-related implementation and automated test evidence reviewed for Day 21. It covers the tested components only and is not a complete WCAG conformance audit.

## 2. Automated test results

The following command was executed from the repository root:

```powershell
npm run test:run --prefix .\frontend -- src/components/ConfirmModal src/components/SegmentedControl src/hooks/useFocusTrap src/components/limits/Limits.accessibility.test.tsx
```

| Component or area | Tests passed |
|---|---:|
| Focus management (`useFocusTrap`) | 4 |
| Confirmation modal (`ConfirmModal`) | 7 |
| Segmented control (`SegmentedControl`) | 5 |
| Limits accessibility (`LimitsDemo`) | 1 |
| **Total** | **17** |

**Observed result:** 4 test files passed, 17 tests passed, 0 test failures.

## 3. Verified behaviour

### 3.1 Focus management

Automated tests verify that focus moves to the first focusable element when activated, Tab and Shift + Tab remain within the focus-trap container, and focus returns to the trigger when the modal closes.

### 3.2 Confirmation modal

Automated tests verify the dialog role and open/closed rendering, confirm and cancel callbacks, Escape cancellation, Escape handling while loading, and disabled action buttons while loading.

### 3.3 Segmented control

Automated tests verify that options render, the selected option exposes `aria-checked="true"`, selection invokes the change callback, ArrowRight navigation selects the next option, and disabled state disables all options.

### 3.4 Limits demo

The `Limits.accessibility.test.tsx` test uses `vitest-axe` against the rendered `LimitsDemo`. It asserts that the rendered demo has no violations with serious or critical impact. This result applies only to that tested demo rendering.

## 4. Test execution note

The test run printed a jsdom warning: `Not implemented: HTMLCanvasElement's getContext() method`. The four test files nevertheless completed successfully. The warning is recorded for transparency and is not described as an accessibility test failure.

## 5. Manual verification still required

The following checks remain pending evidence:

- Full keyboard-only navigation through the application.
- Manual screen-reader testing.
- Visual inspection of focus indicators and contrast.
- Browser and viewport accessibility checks.
- Accessibility review of all application pages and interactive components.

## 6. Scope and limitations

This report covers the four automated test files listed above. It does not claim full WCAG 2.1 or WCAG 2.2 conformance, complete screen-reader support, or a successful manual accessibility audit.

## 7. Related source files

- `frontend/src/hooks/useFocusTrap.ts`
- `frontend/src/hooks/useFocusTrap.test.tsx`
- `frontend/src/components/ConfirmModal/ConfirmModal.tsx`
- `frontend/src/components/ConfirmModal/ConfirmModal.test.tsx`
- `frontend/src/components/SegmentedControl/SegmentedControl.tsx`
- `frontend/src/components/SegmentedControl/SegmentedControl.test.tsx`
- `frontend/src/components/limits/Limits.accessibility.test.tsx`

## 8. Accuracy note

Only test results observed during the Day 21 test execution are recorded as completed. Manual checks and broader application-level verification must be completed before making wider accessibility or WCAG conformance claims.

## Day 25 — Responsive Accessibility Verification

**Date:** December 6, 2026
**Owner:** Rachana

### Automated verification

- Playwright Chromium responsive suite: 67 passed, 0 failed.
- Tested routes: Login, Forbidden, Dashboard, Ledger, Analytics and Security Settings.
- Tested viewport sizes: 320×568, 360×740, 390×844, 414×896, 768×1024, 820×1180, 1024×768, 1280×800, 1440×900 and 1920×1080, plus 844×390 landscape.
- Visible interactive controls on Dashboard passed the 24×24 CSS-pixel minimum-size assertion.
- No horizontal page overflow was detected in the tested Chromium cases.

### Outstanding verification

Firefox, WebKit, Edge, physical-device testing, 44×44 mobile touch-target review, 200% and 400% zoom, screen-reader behavior, modal/date-picker accessibility, reduced-motion and forced-colors checks remain unverified.

These results do not establish full WCAG conformance or complete cross-browser accessibility.
