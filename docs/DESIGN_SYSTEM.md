# LedgerGuard Design System

**Last updated:** 7 December 2026
**Owner:** Rachana
**Status:** Day 26 — UI polish in progress

## 1. Purpose

This document defines the shared visual tokens and UI consistency rules used by the LedgerGuard frontend.

The goal is to maintain a consistent, responsive, accessible interface without introducing new product features.

## 2. Design Tokens

Shared design tokens are defined in `frontend/src/index.css`.

### Typography

| Token | Value | Usage |
|---|---:|---|
| `--font-size-sm` | 13px | Supporting and secondary text |
| `--font-size-base` | 14px | Standard component text |
| `--font-size-md` | 16px | Body and emphasized text |
| `--font-size-lg` | 20px | Section headings |
| `--font-size-xl` | 28px | Large headings |

Use the shared typography tokens instead of repeating hardcoded font sizes.

### Spacing

| Token | Value | Usage |
|---|---:|---|
| `--spacing-xs` | 4px | Very small spacing |
| `--spacing-sm` | 8px | Compact gaps |
| `--spacing-compact` | 12px | Compact padding |
| `--spacing-md` | 16px | Standard spacing |
| `--spacing-lg` | 24px | Section spacing |
| `--spacing-xl` | 32px | Large layout spacing |

Use spacing tokens for repeated margins, padding and gaps where appropriate.

### Border Radius

| Token | Value | Usage |
|---|---:|---|
| `--radius-sm` | 4px | Small controls |
| `--radius-md` | 8px | Standard controls and panels |
| `--radius-card` | 10px | Card surfaces |
| `--radius-lg` | 12px | Larger containers |

### Colors

Use the existing semantic color variables in `frontend/src/index.css`, including:

- `--text-primary`
- `--text-secondary`
- `--surface`
- `--border`
- `--border-color`
- Existing theme-specific accent and status colors

Do not introduce duplicate color values when an appropriate semantic token already exists.

### Shadows

Use the existing shared shadow variables from `frontend/src/index.css`. Avoid adding repeated hardcoded shadow definitions.

## 3. Component Consistency

The following component families should follow the same visual and interaction rules:

- Alerts and notifications
- Amount inputs and form fields
- Charts and statistic cards
- Confirmation dialogs
- Date range picker
- Limits and status indicators
- Security components
- Submission status and transaction results
- Toast notifications

Keep spacing, typography, border radius, icon alignment and surface styling consistent within each component family.

## 4. Interaction States

Review applicable components for these states:

| State | Expected behavior |
|---|---|
| Default | Clear and readable presentation |
| Hover | Subtle visual feedback |
| Focus-visible | Clearly visible keyboard focus |
| Active | Clear pressed or selected state |
| Disabled | Visually distinct and non-interactive |
| Loading | Communicates ongoing work |
| Error | Explains the problem and next action |
| Empty | Provides a helpful explanation |
| Long content | Wraps without breaking the layout |

Not every state applies to every component. See `COMPONENT_STATE_MATRIX.md` for the component review checklist.

## 5. Layering

Use shared z-index tokens in frontend stylesheets.

| Layer | Token | Value |
|---|---|---:|
| Table sticky header | `--z-table-header` | 2 |
| Sticky headers and banners | `--z-sticky` | 10 |
| Floating panels and live details | `--z-floating` | 20 |
| Tooltips | `--z-tooltip` | 30 |
| Alert banners | `--z-banner` | 40 |
| Modal and dialog overlays | `--z-modal` | 1000 |
| Toast notifications | `--z-toast` | 1100 |

Avoid introducing new hardcoded z-index values. Use the appropriate shared token.

## 6. Motion

- Keep routine transitions within approximately 100–250ms.
- Use consistent easing.
- Avoid moving content unexpectedly after user actions.
- Respect `prefers-reduced-motion`.
- Avoid unnecessary animation.

## 7. Accessibility

- Maintain at least 4.5:1 contrast for normal text.
- Maintain at least 3:1 contrast for large text and meaningful UI boundaries.
- Keep keyboard focus visible.
- Ensure controls have accessible names and usable focus order.
- Support responsive reflow and text resizing.
- Respect reduced-motion and forced-colors preferences.

See `CONTRAST_AUDIT.md` and `ACCESSIBILITY_REPORT.md` for current findings and outstanding verification.

## 8. Responsive Layout

- Avoid horizontal page overflow.
- Allow long labels and values to wrap.
- Keep forms and cards usable on narrow screens.
- Check layouts at mobile, tablet and desktop widths.
- Do not rely on fixed widths where flexible sizing is appropriate.

## 9. Implementation Rules

1. Prefer existing shared tokens over repeated hardcoded values.
2. Keep component-specific styles close to their components.
3. Do not change backend behavior as part of UI polish.
4. Do not change teammate-owned chart or end-to-end work without coordination.
5. Verify visual and functional behavior after CSS changes.
6. Keep accessibility and responsive behavior intact.

## 10. Audit Status

The Day 26 token cleanup is in progress.

- Shared typography, spacing and radius tokens are defined.
- Several component styles have been updated to use shared tokens.
- The token audit script identifies candidate hardcoded values for review.
- Not every candidate is a defect; breakpoints, accessibility overrides and one-off geometry may legitimately use fixed values.
- Full contrast, component-state and manual accessibility verification remain outstanding.

No full WCAG 2.2 AA conformance claim is made by this document.

## 11. Related Documentation

- `UI_POLISH_RUBRIC.md`
- `UI_POLISH_REPORT.md`
- `COMPONENT_STATE_MATRIX.md`
- `CONTRAST_AUDIT.md`
- `COPY_DECK.md`
- `ACCESSIBILITY_REPORT.md`
