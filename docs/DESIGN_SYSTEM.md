\# LedgerGuard — Frontend Design System



\*\*Last updated:\*\* 7 December 2026  

\*\*Owner:\*\* Rachana  

\*\*Status:\*\* Day 26 working reference



\## 1. Purpose



This document defines the frontend consistency rules for LedgerGuard. Existing application tokens and component behavior should be reused instead of introducing unnecessary styling variations.



\## 2. Design tokens



The following tokens are currently defined in `src/index.css`:



| Token | Current value | Purpose |

|---|---:|---|

| `--font-size-sm` | 13px | Small text |

| `--font-size-md` | 16px | Standard text |

| `--font-size-lg` | 20px | Large text |

| `--font-size-xl` | 28px | Extra-large text |

| `--spacing-xs` | 4px | Extra-small spacing |

| `--spacing-sm` | 8px | Small spacing |

| `--spacing-md` | 16px | Medium spacing |

| `--spacing-lg` | 24px | Large spacing |

| `--spacing-xl` | 32px | Extra-large spacing |

| `--radius-sm` | 4px | Small radius |

| `--radius-md` | 8px | Medium radius |

| `--radius-lg` | 12px | Large radius |



Use these tokens where appropriate instead of repeating hardcoded values.



\## 3. Component consistency



Components should maintain consistent:



\- Spacing and alignment.

\- Typography and heading hierarchy.

\- Border radius and surface treatment.

\- Button sizes and interaction states.

\- Icon alignment and sizing.

\- Table and card layouts.

\- Error, loading and empty-state presentation.



\## 4. Interaction states



Each applicable interactive component should be reviewed for:



| State | Expected behavior |

|---|---|

| Default | Clear and readable |

| Hover | Consistent visual feedback |

| Focus-visible | Clearly visible keyboard focus |

| Active | Clear interaction feedback |

| Disabled | Visually distinguishable and unavailable |

| Loading | Communicates ongoing activity |

| Error | Explains the problem and next step |

| Empty | Provides useful guidance |

| Long content | Wraps without breaking layout |



Not every state applies to every component.



\## 5. Layering guidelines



Use a consistent layering order:



1\. Normal page content.

2\. Sticky headers.

3\. Notification and banner region.

4\. Modal and dialog overlays.



Exact numeric z-index values must be checked against the existing application before finalizing the scale.



\## 6. Motion guidelines



\- Prefer short transitions in the 100–250ms range.

\- Use consistent easing.

\- Avoid unexpected layout shifts.

\- Respect `prefers-reduced-motion`.

\- Avoid unnecessary animation.



\## 7. Accessibility guidelines



\- Maintain visible keyboard focus.

\- Use semantic HTML and accessible names.

\- Preserve logical keyboard navigation.

\- Ensure sufficient text and UI contrast.

\- Support responsive layouts and text resizing.

\- Check forced-colors and reduced-motion preferences.



Target contrast:

\- Normal text: at least 4.5:1.

\- Large text: at least 3:1.

\- Meaningful UI components: at least 3:1.



Actual contrast results must be measured and documented separately.



\## 8. Responsive behavior



\- Prevent horizontal overflow.

\- Preserve readable content at narrow widths.

\- Keep

