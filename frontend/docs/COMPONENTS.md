# LedgerGuard Frontend Components



## Alerts and banners



Location: `src/components/alerts/`



The alerts module provides accessible inline alerts, security error banners, technical details, retry countdowns, and a shared banner notification system.



### Components



| Component | Purpose |

|---|---|

| `AlertBanner` | Displays an alert with severity, title, message, optional steps, actions, and dismissal |

| `InlineAlert` | Compact inline version of an alert |

| `SecurityErrorBanner` | Displays security/API errors and retry information |

| `TechnicalDetails` | Shows expandable technical information with copy actions |

| `RetryCountdown` | Displays the time remaining before retry is available |

| `BannerProvider` | Provides shared banner state and notification methods |

| `BannerRegion` | Displays active banners in priority order |



### Severity and accessibility



Supported severities:



\- `info`

\- `success`

\- `warning`

\- `error`

\- `critical`



Information, success, and warning alerts use the `status` role. Error and critical alerts use the `alert` role.



Severity labels and icons provide information in addition to color. Dismissible alerts support keyboard interaction.



### Security error handling



`SecurityErrorBanner` supports technical details such as:



\- Backend error code

\- Trace ID

\- Retry countdown

\- Retry action



Example:



```tsx

<SecurityErrorBanner

&#x20; title="Request temporarily rejected"

&#x20; details={{

&#x20;   code: "TIMESTAMP\_SKEW",

&#x20;   traceId: "trace-example-001",

&#x20; }}

&#x20; retryAfterSeconds={12}

&#x20; onRetry={handleRetry}

>

&#x20; The server asked you to wait before retrying.

</SecurityErrorBanner>

```



The default security error note is:



> No transaction was created. Nothing was charged.



Backend error codes and trace IDs should be displayed as received. The frontend must not invent backend error codes or claim that a transaction succeeded when the server rejected it.



### Retry behavior



`RetryCountdown` uses elapsed time rather than relying only on the number of timer ticks. It cleans up its timer when unmounted and announces important countdown changes without announcing every second.



Invalid, zero, or negative retry durations are treated as immediately available.



A retry must use a fresh request signature, timestamp, and nonce. The frontend must not reuse a previous signature or nonce.



### Shared banner notifications



`BannerProvider` provides the `useBanners` hook.



The hook exposes:



\- `banners`: current banner entries

\- `show(spec)`: adds or updates a banner

\- `dismiss(id)`: dismisses a banner

\- `clear(scope?)`: clears all banners or banners belonging to a scope



`BannerRegion` displays up to three banners. The priority order is:



1\. Critical

2\. Error

3\. Warning

4\. Information

5\. Success



Newer banners appear first within the same priority. Additional banners remain available in provider state.



### Application integration



The application uses `BannerProvider` and `BannerRegion` at the application root so pages can access shared notifications.



### Development and validation



Run these commands from the `frontend` directory:



```powershell

npm run build

npm run test:run

npm run lint

```



The alerts demo is available in `src/components/alerts/Alerts.demo.tsx`.



### Scope and integration notes



This frontend component work provides the UI for displaying request-signing and security errors. It does not independently implement RS256 request signing, backend signature verification, Redis nonce protection, or key management. Those responsibilities belong to the relevant integration and backend services.



Backend endpoint behavior must be verified before describing it as integrated.




