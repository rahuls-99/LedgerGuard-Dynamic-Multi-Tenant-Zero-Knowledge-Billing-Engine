\# LedgerGuard — Component State Matrix



\*\*Last updated:\*\* 7 December 2026  

\*\*Owner:\*\* Rachana  

\*\*Status:\*\* Review checklist — not final sign-off



\## 1. Purpose



Track the expected UI states for the existing frontend component families and identify areas requiring visual and accessibility verification.



\## 2. State matrix



Legend:

\- \*\*Review:\*\* State must be checked.

\- \*\*N/A:\*\* State may not apply to that component.

\- \*\*Pending:\*\* Visual or manual verification has not yet been recorded.



| Component family | Default | Hover | Focus | Active | Disabled | Loading | Error | Empty | Long content |

|---|---|---|---|---|---|---|---|---|---|

| Alerts | Review | N/A | Review | N/A | Review | N/A | Review | N/A | Review |

| AmountInput | Review | Review | Review | Review | Review | N/A | Review | N/A | Review |

| Charts | Review | N/A | N/A | N/A | N/A | Review | Review | Review | Review |

| ConfirmModal | Review | Review | Review | Review | Review | N/A | Review | N/A | Review |

| DateRangePicker | Review | Review | Review | Review | Review | N/A | Review | Review | Review |

| FormField | Review | Review | Review | Review | Review | N/A | Review | N/A | Review |

| Limits | Review | N/A | Review | N/A | Review | Review | Review | Review | Review |

| Live components | Review | Review | Review | N/A | N/A | Review | Review | Review | Review |

| Security | Review | Review | Review | Review | Review | Review | Review | N/A | Review |

| SegmentedControl | Review | Review | Review | Review | Review | N/A | N/A | N/A | Review |

| Select | Review | Review | Review | Review | Review | N/A | Review | Review | Review |

| StatCard | Review | N/A | N/A | N/A | N/A | Review | Review | Review | Review |

| SubmissionStatus | Review | N/A | Review | N/A | N/A | Review | Review | N/A | Review |

| Toast | Review | N/A | Review | N/A | N/A | N/A | Review | N/A | Review |

| TransactionResultCard | Review | N/A | Review | N/A | N/A | Review | Review | N/A | Review |

| TransactionSummary | Review | N/A | Review | N/A | N/A | Review | Review | Review | Review |



\## 3. Verification criteria



For applicable states, verify:



\- Default: readable content and consistent styling.

\- Hover: visible pointer feedback without relying on hover alone.

\- Focus: keyboard focus is clearly visible.

\- Active: interaction feedback is consistent.

\- Disabled: state is distinguishable and unavailable controls cannot be activated.

\- Loading: progress is communicated without unexpected layout shifts.

\- Error: message explains the problem and next action.

\- Empty: helpful guidance is displayed.

\- Long content: text wraps without clipping or horizontal overflow.



\## 4. Accessibility checks



\- Keyboard operation and logical focus order.

\- Accessible names and semantic roles.

\- Sufficient text and UI contrast.

\- Screen-reader announcements for dynamic status changes.

\- Reduced-motion behavior.

\- Responsive behavior at narrow widths and zoom.



\## 5. Verification status



This matrix is an inventory and review checklist. It does not claim that every listed state has already been visually or manually tested.



Update each state with actual evidence as verification is completed. Record unavailable or non-applicable states rather than marking them passed without evidence.



\*\*Overall status: Pending component-by-component review.\*\*

