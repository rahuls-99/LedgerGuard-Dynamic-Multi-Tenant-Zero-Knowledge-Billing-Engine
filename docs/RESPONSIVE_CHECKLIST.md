

\# LedgerGuard Responsive and Mobile Verification Checklist



**Last updated:** Day 25 â€” December 6, 2026

**Owner:** Rachana

**Status:** Checklist prepared â€” manual verification pending



\## 1. Mobile browser and device checks



\### iOS Safari



\- [ ] Verify login and form inputs use at least 16px font size.

\- [ ] Verify the on-screen keyboard does not cover the focused input or submit button.

\- [ ] Verify safe-area spacing around the notch and home indicator.

\- [ ] Verify dialogs and date pickers fit within the available screen.

\- [ ] Verify sticky headers do not cover focused content.

\- [ ] Verify scrolling works inside long panels and dialogs.

\- [ ] Verify landscape orientation.



\### Android Chrome



\- [ ] Verify login and form inputs remain usable with the on-screen keyboard.

\- [ ] Verify buttons and controls are easy to tap.

\- [ ] Verify charts and tables remain usable on narrow screens.

\- [ ] Verify notifications and banners do not cover important actions.

\- [ ] Verify landscape orientation.

\- [ ] Verify safe-area spacing where the device requires it.



\## 2. Responsive viewport checks



Required viewport sizes:



\- [ ] 320Ã—568

\- [ ] 360Ã—740

\- [ ] 390Ã—844

\- [ ] 414Ã—896

\- [ ] 768Ã—1024

\- [ ] 820Ã—1180

\- [ ] 1024Ã—768

\- [ ] 1280Ã—800

\- [ ] 1440Ã—900

\- [ ] 1920Ã—1080

\- [ ] 844Ã—390 landscape



Chromium automated overflow tests passed for all configured routes and viewport sizes. Other browsers remain untested.



\## 3. Zoom and text reflow



\- [ ] Verify the application at 200% browser zoom.

\- [ ] Verify reflow at 400% zoom where applicable.

\- [ ] Verify long transaction IDs and descriptions wrap without hiding important information.

\- [ ] Verify large Indian currency values remain readable.

\- [ ] Verify system text scaling does not hide controls or actions.



\## 4. Navigation, forms and dialogs



\- [ ] Verify login navigation on mobile.

\- [ ] Verify ledger filters and expanded rows.

\- [ ] Verify transaction form fields and confirmation actions.

\- [ ] Verify security key registration and revocation dialogs.

\- [ ] Verify notification panel open and close behavior.

\- [ ] Verify date picker close controls remain reachable at 320px.

\- [ ] Verify focused elements are not hidden behind sticky headers or banners.



\## 5. Charts, tables and notifications



\- [ ] Verify charts resize when the viewport changes.

\- [ ] Verify chart legends wrap.

\- [ ] Verify the table alternative is usable on touch devices.

\- [ ] Verify multiple notification banners do not overlap important controls.

\- [ ] Verify long labels and descriptions remain readable.



\## 6. Accessibility and system preferences



\- [ ] Verify keyboard-only navigation.

\- [ ] Verify visible focus indicators.

\- [ ] Verify reduced-motion preference.

\- [ ] Verify forced-colors mode.

\- [ ] Verify accessible names and screen-reader announcements.

\- [ ] Verify touch targets are at least 24Ã—24 CSS pixels.

\- [ ] Aim for 44Ã—44 CSS-pixel touch targets on mobile.



\## 7. Live update behavior



\- [ ] Verify live updates pause when the browser tab is in the background.

\- [ ] Verify live updates resume when the tab becomes active.

\- [ ] Verify connection and reconnection states are understandable.

\- [ ] Verify unsupported streaming capability has a clear fallback message.



\## 8. Verification record



| Environment | Result |

|---|---|

| Chromium automated responsive tests | 67 passed |

| Firefox | Not run |

| WebKit | Not run |

| iPhone Safari physical device | Not run |

| Android Chrome physical device | Not run |

| Zoom and text scaling | Pending |

| Keyboard and screen reader | Pending |

| Reduced motion and forced colors | Pending |



Only check an item after it has actually been verified. Record failures in `BUGS.md` and summarize browser-specific findings in `CROSS\_BROWSER\_REPORT.md`.
