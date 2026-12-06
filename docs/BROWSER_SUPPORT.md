

\# LedgerGuard Browser Support Policy



**Last updated:** Day 25 â€” December 6, 2026

**Owner:** Rachana

**Status:** Proposed policy â€” approval pending



\## 1. Supported browsers



LedgerGuard targets the following browser versions:



| Browser | Support policy |

|---|---|

| Google Chrome desktop | Latest two stable major versions |

| Microsoft Edge desktop | Latest two stable major versions |

| Mozilla Firefox desktop | Latest two stable major versions |

| Safari on macOS | Latest two major versions |

| Safari on iOS | Latest two major versions |

| Chrome on Android | Latest stable version |



Supported browsers should provide the platform features required by LedgerGuard, including CSS custom properties and Fetch API streaming where live updates are used.



\## 2. Best-effort browsers



The following browsers may work but are not part of the primary test commitment:



\- Samsung Internet

\- Firefox for Android

\- Older Safari versions outside the supported range



Issues specific to these browsers will be assessed according to severity and available testing resources.



\## 3. Unsupported browsers



\- Internet Explorer

\- Browsers without CSS custom properties

\- Browsers without the Fetch streaming capabilities required for live updates



Where browser capabilities are insufficient, the application should display a clear unsupported-browser message rather than silently failing.



\## 4. Build target and browser configuration



Current repository inspection:



\- No Browserslist configuration file was found.

\- `vite.config.js` does not explicitly configure `build.target`.

\- Vite's default build target is currently in effect.

\- No explicit compatibility lint plugin is configured.



The build target and browser policy should be reviewed together whenever the supported browser range changes.



\## 5. Feature compatibility audit



The following features require verification across supported browsers:



| Feature | Required handling |

|---|---|

| CSS custom properties | Required; unsupported browsers are outside policy |

| CSS `min()` | Verify use and provide fallback if required |

| `100dvh` | Retain `100vh` fallback |

| Safe-area environment variables | Use `env()` with fallback spacing |

| Dialog and `inert` | Verify modal behavior and focus management |

| `:focus-visible` | Provide a visible keyboard focus fallback |

| `Intl.NumberFormat` | Verify Indian currency formatting |

| `Intl.DateTimeFormat` | Verify UTC date formatting |

| Fetch `ReadableStream` | Required for live streaming features |

| `navigator.clipboard` | Provide a fallback or clear failure feedback |

| `crypto.randomUUID` | Provide a secure supported fallback if required |

| `prefers-reduced-motion` | Respect reduced-motion preference |

| `forced-colors` | Preserve visible controls and focus indicators |

| CSS `:has()` | Avoid relying on it unless usage and fallback are verified |



\## 6. Testing status



| Browser | Automated status |

|---|---|

| Chromium | 67 responsive tests passed |

| Firefox | Not run â€” browser binary unavailable |

| WebKit | Not run â€” browser binary unavailable |

| Microsoft Edge | Not run |

| iOS Safari on a physical device | Not run |

| Android Chrome on a physical device | Not run |



The Chromium results cover the configured responsive routes and viewport sizes. They do not establish full browser compatibility.



\## 7. Mobile and accessibility requirements



\- Form controls should use at least 16px text to prevent unwanted iOS input zoom.

\- Touch targets must be at least 24Ã—24 CSS pixels; aim for 44Ã—44 on mobile.

\- Full-height layouts should use `100vh` fallback and `100dvh` where supported.

\- Account for device safe areas around notches and home indicators.

\- Verify keyboard visibility, modal scrolling, landscape layout and touch interactions.

\- Respect system reduced-motion and forced-colors preferences.

\- Verify text reflow at 200% and 400% zoom.



\## 8. Policy maintenance



Review this policy when:



\- Browser support requirements change.

\- Vite build target changes.

\- A browser-specific compatibility issue is discovered.

\- Real-device testing identifies a regression.



Record untested browsers and unresolved compatibility issues in `CROSS\_BROWSER\_REPORT.md`. Do not mark a browser as passed unless its tests were actually executed.
