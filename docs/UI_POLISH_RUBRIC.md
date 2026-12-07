# LedgerGuard UI Polish Rubric

**Last updated:** Day 26 — December 6, 2026  
**Owner:** Rachana  
**Status:** In progress

## 1\. Design Tokens

* \[ ] Use design tokens for colors, spacing, typography, radii, shadows and z-index.
* \[ ] No unexplained hardcoded design values outside token files.
* \[ ] Document the z-index hierarchy.
* \[ ] Verify text contrast (4.5:1) and large text/UI contrast (3:1).

## 2\. Component Consistency

* \[ ] Default, hover, focus-visible, active and disabled states are consistent.
* \[ ] Loading, error, empty and long-content states are covered.
* \[ ] Disabled states explain why an action is unavailable.
* \[ ] Spacing, typography, icons, cards and tables follow shared rules.
* \[ ] No unexpected layout shifts.

## 3\. Content and Wording

* \[ ] Use consistent LedgerGuard vocabulary.
* \[ ] Use "transaction", "rolled back" and "declined" consistently.
* \[ ] Use "Nothing was charged." when no money moved.
* \[ ] Display UTC wherever dates or times are shown.
* \[ ] Use Indian currency grouping.
* \[ ] No rendered null, undefined or NaN values.
* \[ ] Keep messages calm, concise and actionable.

## 4\. Motion and Branding

* \[ ] Motion uses consistent 100–250ms durations and easing.
* \[ ] Reduced-motion preferences are respected.
* \[ ] Interactions do not cause unexpected content movement.
* \[ ] Page titles follow "Page - LedgerGuard".
* \[ ] Favicon and theme color are configured.
* \[ ] Empty states and 404 page provide clear guidance.

## 5\. Accessibility and Responsive Layout

* \[ ] Visible keyboard focus and logical focus order.
* \[ ] Keyboard navigation works across key flows.
* \[ ] Dialogs support Escape and do not trap focus incorrectly.
* \[ ] Skip navigation is available.
* \[ ] Layout reflows at 320px.
* \[ ] Reduced motion and forced-colors modes are supported.
* \[ ] Three key user flows receive accessibility verification.
* \[ ] Record untested assistive-technology and device checks honestly.

## 6\. Required Evidence

* \[ ] Token audit script and results.
* \[ ] Contrast audit table.
* \[ ] Component state matrix.
* \[ ] Copy deck and design system documentation.
* \[ ] UI polish report with before/after evidence where available.
* \[ ] Updated accessibility report with remaining gaps.
* \[ ] Lint, build, Vitest and Playwright results recorded.

## 7\. Release Rule

Do not claim accessibility or cross-browser sign-off for checks that were not executed. Keep existing tests green and document every known limitation.

