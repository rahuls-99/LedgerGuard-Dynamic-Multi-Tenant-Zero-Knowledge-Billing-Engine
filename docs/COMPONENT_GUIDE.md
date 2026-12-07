# LedgerGuard Frontend Component Guide

**Last updated:** 7 December 2026
**Owner:** Rachana
**Audience:** Frontend developers
**Status:** Draft — source and release-candidate verification pending

## 1. Purpose

This guide explains the frontend component families, their intended use,
shared design rules, and the checks required when adding or changing a component.

The implementation in `frontend/src/components/` is the source of truth
for exported names, props, defaults, and behavior.

Related references:
- `DESIGN_SYSTEM.md` — shared visual tokens and design rules
- `COMPONENT_STATE_MATRIX.md` — component state review checklist
- `ACCESSIBILITY_REPORT.md` — accessibility implementation and verification status
- `CONTRAST_AUDIT.md` — token-level contrast findings
- `COPY_DECK.md` — approved interface wording

## 2. Component inventory

The following component families are present in the frontend source tree.

| Component or family | Purpose | When to use |
|---|---|---|
| AmountInput | Monetary amount entry | When a user must enter an amount |
| FormField | Form field presentation | To provide consistent field labels and supporting content |
| Select | Selection control | When a user chooses from available options |
| SegmentedControl | Segmented selection | For a small set of mutually exclusive choices |
| DateRangePicker | Date range selection | When a user filters data by date |
| ConfirmModal | Confirmation dialog | Before an action requiring confirmation |
| Toast | Temporary feedback | For brief action feedback |
| alerts | Alert and notification components | For important messages that need to remain visible |
| SubmissionStatus | Submission feedback | To communicate submission progress or outcome |
| TransactionResultCard | Transaction outcome | To present a transaction result |
| TransactionSummary | Transaction summary | To present transaction information |
| StatCard | Key metric display | For a dashboard metric |
| charts | Chart components | To visualize analytics data |
| limits | Billing limit components | To communicate usage and limit status |
| live | Live update components | To communicate connection and new-item status |
| security | Security-related components | To present key and security information |

Exact exported component names, props, defaults, and test locations must be
checked in the relevant source and test files before use. This guide does not
replace TypeScript declarations or implementation documentation.

## 3. Common interaction states

Review each applicable state against the component implementation and tests.

| State | Review expectation |
|---|---|
| Default | Content and controls are readable |
| Hover | Pointer interaction has clear feedback where applicable |
| Focus-visible | Keyboard focus is visible |
| Active or selected | Current selection or pressed state is clear |
| Disabled | Unavailable controls cannot be activated |
| Loading | Ongoing work is communicated |
| Error | The problem and available next action are clear |
| Empty | The absence of data is explained |
| Long content | Text and values wrap without breaking the layout |

Not every state applies to every component. Do not claim a state is implemented
or tested without checking its source and test evidence.

## 4. Accessibility checklist

Before adding or changing a component, check:

- Interactive controls have meaningful accessible names.
- Form controls have associated labels and understandable instructions.
- Keyboard users can reach and operate interactive elements.
- Focus indicators remain visible.
- Dialogs provide appropriate dialog semantics and keyboard behavior.
- Status and error messages are available to assistive technology.
- Information is not communicated through colour alone.
- Text and meaningful UI boundaries use the contrast requirements in
  `DESIGN_SYSTEM.md`.
- Reduced-motion preferences are respected where motion is used.
- Responsive layouts remain usable at narrow viewport widths.

Automated checks do not replace manual screen-reader, zoom, and keyboard review.
See `ACCESSIBILITY_REPORT.md` for the current verification status.

## 5. Shared implementation rules

1. Money values must remain strings at the frontend boundary.
2. The server computes authoritative totals; the frontend must not invent them.
3. Never communicate status using colour alone.
4. Reuse semantic design tokens from `frontend/src/index.css`.
5. Use shared z-index tokens instead of introducing arbitrary layer values.
6. Preserve responsive behavior and keyboard accessibility.
7. Do not change backend behavior as part of frontend component work.

See `DESIGN_SYSTEM.md` for the authoritative token values and layering rules.

## 6. Feedback component selection

| Need | Preferred component family |
|---|---|
| Brief action confirmation | Toast |
| Important message that remains visible | Alert or banner |
| Message associated with a specific field or section | Inline alert |
| Action requiring user confirmation | ConfirmModal |

Use the existing implementation and approved wording in `COPY_DECK.md`.
Do not introduce duplicate feedback patterns for the same purpose.

## 7. Adding or changing a component

1. Check whether an existing component already meets the requirement.
2. Follow the existing folder and naming conventions in `frontend/src/components/`.
3. Define and document the component's actual TypeScript props.
4. Add or update tests for relevant behavior and interaction states.
5. Check accessible names, keyboard behavior, and error feedback.
6. Reuse design tokens and responsive styles.
7. Update this guide and the component state matrix when necessary.
8. Run the relevant tests and frontend checks before submitting the change.

## 8. Props, examples, and test references

The authoritative references for exact props, minimal usage examples, and test
coverage are the component source files and their corresponding test files
under `frontend/src/components/`.

Do not copy guessed prop names or test IDs into documentation. Add a
component-specific example only after confirming its exported API.

## 9. Screenshots

Final release screenshots must be captured from the actual release candidate
and listed in `screenshots/final/INDEX.md`.

No screenshot is claimed by this draft. Do not use development screenshots as
release-candidate evidence.

## 10. Verification status

This guide records the component families and shared design rules identified
in the current repository. It is not a claim that every component state,
accessibility requirement, or visual behavior has passed manual verification.

See:
- `COMPONENT_STATE_MATRIX.md`
- `ACCESSIBILITY_REPORT.md`
- `CONTRAST_AUDIT.md`
- `UI_POLISH_REPORT.md`


## 11. Verified component API reference

### StatCard

**Source:** `frontend/src/components/StatCard/StatCard.tsx`  
**Test reference:** `frontend/src/components/StatCard/StatCard.test.tsx`

| Prop | Type | Default |
|---|---|---|
| title | `string` | Required |
| value | `string \| number` | Required |
| changePercent | `string \| null` | `undefined` |
| goodDirection | `'up' \| 'down' \| 'neutral'` | `'up'` |
| comparisonLabel | `string` | `undefined` |
| variant | `StatCardVariant` | `'default'` |
| loading | `boolean` | `false` |
| refreshing | `boolean` | `false` |
| error | `boolean` | `false` |
| breakdown | `{ label: string; value: string \| number }[]` | `[]` |

**Variants:** `default`, `compact`, `breakdown`.

**Implemented states:** loading (`aria-busy`), error (`role="alert"`), refreshing (`role="status"`), and breakdown when entries are supplied.

**Use:** Dashboard metrics. Do not use as an editable balance control.

### ConfirmModal

**Source:** `frontend/src/components/ConfirmModal/ConfirmModal.tsx`
**Test reference:** `frontend/src/components/ConfirmModal/ConfirmModal.test.tsx`

| Prop | Type | Default |
|---|---|---|
| open | `boolean` | Required |
| title | `string` | Required |
| summary | `ReactNode` | Required |
| confirmLabel | `string` | Required |
| cancelLabel | `string` | Required |
| onConfirm | `() => void` | Required |
| onCancel | `() => void` | Required |
| loading | `boolean` | `false` |
| variant | `'default' \| 'danger'` | `'default'` |
| warning | `string` | Default money-movement warning |
| confirmDisabled | `boolean` | `false` |

**Implemented behavior:** Hidden when `open` is false; loading disables both actions and prevents Escape/backdrop dismissal; `confirmDisabled` disables confirmation.

**Accessibility:** Modal dialog semantics, labelled title and description, focus trap, Escape dismissal when not loading, and initial focus on the cancel button.

**Use:** Confirm consequential actions such as money movement. Do not use as a general-purpose content dialog.

### FormField

**Source:** `frontend/src/components/FormField/FormField.tsx`
**Test reference:** `frontend/src/components/FormField/FormField.test.tsx`

| Prop | Type | Default |
|---|---|---|
| id | `string` | Required |
| label | `string` | Required |
| children | `ReactNode` | Required |
| hint | `string` | `undefined` |
| error | `string` | `undefined` |
| required | `boolean` | `false` |

**Implemented behavior:** Renders a label, control, optional hint and optional error. Adds hint/error IDs to the control's `aria-describedby` when the child is a valid React element.

**Accessibility:** Associates the label using `htmlFor`; sets `aria-invalid` when an error exists; exposes errors with `role="alert"`; marks required fields with an accessible required indicator.

**Use:** Keep form labels, hints and validation messages consistent. Pass a single accessible control as the child when automatic ARIA attributes are needed.

### DateRangePicker

**Source:** `frontend/src/components/DateRangePicker/DateRangePicker.tsx`
**Types:** `frontend/src/components/DateRangePicker/types.ts`
**Test reference:** `frontend/src/components/DateRangePicker/DateRangePicker.test.tsx`

| Prop | Type | Default |
|---|---|---|
| value | `DateRangeValue` | Required |
| onChange | `(value: DateRangeValue) => void` | Required |
| maxDate | `string` | Required |
| minDate | `string` | `undefined` |
| maxRangeDays | `number` | `366` |
| presets | `PresetId[]` | `['last7Days', 'last30Days', 'thisMonth', 'lastMonth']` |
| disabled | `boolean` | `false` |
| label | `string` | `'Date range'` |
| error | `string` | `undefined` |

**Value shape:** `{ from: string; to: string }`, using YYYY-MM-DD dates.

**Implemented behavior:** UTC date selection, preset ranges, calendar navigation, manual date entry, minimum/maximum date validation and maximum range validation. Apply calls `onChange`; Cancel closes without applying.

**Accessibility:** Dialog semantics, labelled dialog, keyboard calendar navigation, focus management, background inertness, Escape dismissal and accessible validation errors.

**Use:** Analytics date-range filtering. Keep dates in UTC.

### SegmentedControl

**Source:** `frontend/src/components/SegmentedControl/SegmentedControl.tsx`

| Prop | Type | Default |
|---|---|---|
| options | `SegmentedControlOption[]` | Required |
| value | `string` | Required |
| onChange | `(value: string) => void` | Required |
| disabled | `boolean` | `false` |

**Option shape:** `{ label: string; value: string }`.

**Implemented behavior:** Renders selectable options; clicking an option calls `onChange`. Left and right arrow keys move selection, including wrapping at either end.

**Accessibility:** Radio group and radio roles, `aria-checked`, selected-option tab stop, and disabled state.

**Use:** Choose one option from a small set of mutually exclusive choices.

### Select

**Source:** `frontend/src/components/Select/Select.tsx`

| Prop | Type | Default |
|---|---|---|
| id | `string` | Required |
| label | `string` | Required |
| options | `SelectOption[]` | Required |
| value | `string` | Required |
| onChange | `(value: string) => void` | Required |
| error | `string` | `undefined` |
| disabled | `boolean` | `false` |
| required | `boolean` | `false` |
| placeholder | `string` | `'Select an option'` |

**Option shape:** `{ label: string; value: string }`.

**Implemented behavior:** Controlled native select; selection calls `onChange`. Supports placeholder, disabled and required states, and optional validation error.

**Accessibility:** Explicit label association, `aria-invalid`, error description association and error announcement using `role="alert"`.

**Use:** Choose one item from a list of options.

### Toast

**Source:** `frontend/src/components/Toast/Toast.tsx`
**Types:** `frontend/src/components/Toast/toast.types.ts`

| Prop | Type | Default |
|---|---|---|
| toast | `ToastItem` | Required |
| onDismiss | `(id: string) => void` | Required |

**ToastItem fields:**

| Field | Type |
|---|---|
| id | `string` |
| type | `'success' \| 'error' \| 'rollback' \| 'warning' \| 'info'` |
| title | `string` |
| message | `string` (optional) |
| traceId | `string` (optional) |
| action | `ToastAction` (optional) |
| duration | `number` |

**Implemented behavior:** Automatically dismisses after its duration; duration `0` prevents automatic dismissal. Timer pauses on hover or focus and resumes afterward. Supports optional message, trace ID copying, action button and manual dismissal.

**Accessibility:** Decorative icons are hidden from assistive technology; close button has an accessible label; Escape dismisses the notification.

**Use:** Show brief transaction feedback. Do not use notifications as the only way to communicate critical transaction status.

### TransactionResultCard

**Source:** `frontend/src/components/TransactionResultCard/TransactionResultCard.tsx`

| Prop | Type | Default |
|---|---|---|
| variant | `TransactionResultVariant` | Required |
| title | `string` | Required |
| message | `string` | Required |
| details | `TransactionDetail[]` | `[]` |
| traceId | `string` | `undefined` |
| actions | `TransactionResultAction[]` | `[]` |
| note | `string` | `undefined` |

**Variants:** `success`, `failed`, `rolledBack`.

**Detail shape:** `{ label: string; value: string }`.

**Action shape:** `{ label: string; onClick: () => void }`.

**Implemented behavior:** Displays transaction outcome, optional details, trace ID, note and actions. Supports copying transaction IDs and trace IDs. Rolled-back results display “Nothing was charged.”

**Accessibility:** Success uses `role="status"` and polite announcements; failed and rolled-back results use `role="alert"` and assertive announcements. Copy buttons have accessible labels.

**Use:** Present the final result of a transaction. Keep the outcome and transaction reference visible.

### TransactionSummary

**Source:** `frontend/src/components/TransactionSummary/TransactionSummary.tsx`

| Prop | Type | Default |
|---|---|---|
| type | `string` | Required |
| wallet | `string` | Required |
| amount | `string` | Required |
| currency | `string` | Required |
| description | `string` | Required |

**Implemented behavior:** Displays transaction type, wallet, formatted amount, currency and description. Uses locale-aware currency formatting, preserves supplied decimal digits and falls back to displaying the currency and original amount if formatting fails. Empty descriptions display “No description provided.”

**Accessibility:** Uses semantic description-list markup (`dl`, `dt`, `dd`). The description's `title` attribute exposes its full text when visually truncated.

**Use:** Summarize transaction details before confirmation. Supply a valid currency code for locale-aware formatting.

### AmountInput

**Source:** `frontend/src/components/AmountInput/AmountInput.tsx`

| Prop | Type | Default |
|---|---|---|
| value | `string` | Required |
| onChange | `(value: string) => void` | Required |
| currency | `string` | Required |
| maxDecimals | `number` | `2` |
| maxIntegerDigits | `number` | `13` |
| error | `string` | `undefined` |
| disabled | `boolean` | `false` |

**Implemented behavior:** Sanitizes input to digits and one decimal point, limits integer and decimal digits, and displays an Indian-locale currency preview. Prevents mouse-wheel and arrow-key changes.

**Accessibility:** Uses decimal input mode, sets `aria-invalid` and `aria-describedby` when an error is present, and announces errors with `role="alert"`. The component source does not render its own visible label; the parent should provide one.

**Use:** Collect monetary amounts with currency-aware preview and validation feedback.

### AlertBanner

**Source:** `frontend/src/components/alerts/AlertBanner.tsx`
**Test reference:** `frontend/src/components/alerts/AlertBanner.test.tsx`

| Prop | Type | Default |
|---|---|---|
| id | `string` | Generated ID |
| severity | `BannerSeverity` | Required |
| title | `string` | Required |
| children | `ReactNode` | `undefined` |
| steps | `string[]` | `undefined` |
| details | `AlertBannerDetails` | `undefined` |
| actions | `BannerAction[]` | `undefined` |
| dismissible | `boolean` | `false` |
| persistent | `boolean` | `false` |
| onDismiss | `() => void` | `undefined` |
| announce | `boolean` | `true` |
| variant | `'banner' \| 'inline' \| 'compact'` | `'banner'` |
| icon | `boolean` | `true` |
| headingLevel | `2 \| 3 \| 4` | `2` |

**Severity values:** `info`, `success`, `warning`, `error`, `critical`.

**Action shape:** `{ label: string; onClick?: () => void; href?: string; variant?: 'primary' \| 'secondary' }`.

**Details shape:** Optional `code`, `traceId`, `httpStatus` and `serverTimeLabel`.

**Implemented behavior:** Supports banner, inline and compact layouts; optional recovery steps, technical details and link/button actions. Dismissal is available only when `dismissible` is true and `persistent` is false.

**Accessibility:** Uses a severity-derived announcement role when `announce` is enabled, a labelled section, configurable heading level, hidden decorative icon and an accessible dismiss button. Dismissal moves focus to another available control in the notification region when possible.

**Use:** Communicate important application, validation or security conditions with clear next steps. Use persistent alerts for conditions that must not be dismissed.

### LimitMeter

**Source:** `frontend/src/components/limits/LimitMeter.tsx`
**Test reference:** `frontend/src/components/limits/LimitMeter.test.tsx`

| Prop | Type | Default |
|---|---|---|
| label | `string` | Required |
| usedLabel | `string` | Required |
| limitLabel | `string` | Required |
| remainingLabel | `string` | `undefined` |
| percentLabel | `string` | Required |
| percentValue | `string` | Required |
| status | `LimitStatus` | Required |
| blocking | `boolean` | `false` |
| enforced | `boolean` | `false` |
| periodLabel | `string` | Required |
| variant | `'default' \| 'compact'` | `'default'` |
| loading | `boolean` | `false` |
| refreshing | `boolean` | `false` |

**Status values:** `OK`, `WARNING`, `EXCEEDED`.

**Implemented behavior:** Displays used, limit and optional remaining values, percentage, status and enforcement period. Shows a skeleton while loading, an unavailable message for invalid percentage values, and a blocking message when charges are blocked.

**Accessibility:** Uses a labelled group, marks refreshing content as busy and announces updates through a status element. Includes a screen-reader summary; the visual progress track is hidden from assistive technology.

**Use:** Show current usage against a billing or resource limit. Distinguish informational limits from enforced limits and clearly communicate blocking status.

### LiveIndicator

**Source:** `frontend/src/components/live/LiveIndicator.tsx`
**Test reference:** `frontend/src/components/live/LiveIndicator.test.tsx`

| Prop | Type | Default |
|---|---|---|
| state | `LiveState` | Required |
| variant | `'compact' \| 'full'` | `'full'` |
| lastEventLabel | `string` | `undefined` |
| attempt | `number` | `undefined` |
| onRetry | `() => void` | `undefined` |

**Live states:** `live`, `connecting`, `reconnecting`, `paused`, `offline`, `limited`, `unauthorized`, `failed`, `disabled`.

**Implemented behavior:** Displays connection state and description, optional last-update label and reconnect attempt. Expandable details close with Escape. Retry is available for failed, limited or paused states when `onRetry` is provided.

**Accessibility:** State trigger is a labelled button with `aria-expanded`; decorative icons are hidden from assistive technology; expanded details use `role="status"`.

**Use:** Communicate live-update connection health. Do not imply that data is current when the state is offline, paused or failed.

### PublicKeyInput

**Source:** `frontend/src/components/security/PublicKeyInput.tsx`
**Related test reference:** `frontend/src/components/security/Security.accessibility.test.tsx`

| Prop | Type | Default |
|---|---|---|
| value | `string` | Required |
| onChange | `(value: string) => void` | Required |

**Implemented behavior:** Controlled PEM public-key textarea. Validates after the input is touched or loses focus. Provides a Clear key action and displays validation feedback. Warns users to paste only public keys, never private keys or certificates.

**Accessibility:** Explicit label, help and result descriptions, `aria-invalid` validation state, and polite or assertive announcements depending on the validation result.

**Use:** Collect and validate a public key during security-key registration. Never request private keys or certificates.

### SubmissionStatus

**Source:** `frontend/src/components/SubmissionStatus/SubmissionStatus.tsx`
**Test reference:** `frontend/src/components/SubmissionStatus/SubmissionStatus.test.tsx`

| Prop | Type | Default |
|---|---|---|
| status | `SubmissionState` | Required |
| message | `string` | `undefined` |
| onRetry | `() => void` | `undefined` |
| onViewLedger | `() => void` | `undefined` |
| onEdit | `() => void` | `undefined` |

**Submission states:** `idle`, `submitting`, `retrying`, `success`, `failed`, `unknown`.

**Implemented behavior:** Displays a state-specific message or supplied custom message. Failed and unknown states can show Retry and Edit actions. Success can show View in ledger. Actions appear only when their callbacks are provided.

**Accessibility:** Uses a semantic section with `aria-live="polite"` and `aria-atomic="true"`. Decorative status icons are hidden from assistive technology. Actions use native buttons.

**Use:** Communicate transaction-submission progress and outcome. For an unknown result, explain that the outcome could not be confirmed and that retrying is safe.
