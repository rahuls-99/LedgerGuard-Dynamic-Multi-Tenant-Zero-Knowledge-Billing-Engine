\# LedgerGuard — Contrast Audit



\*\*Last updated:\*\* 7 December 2026  

\*\*Owner:\*\* Rachana  

\*\*Status:\*\* Initial token-level audit



\## 1. Contrast requirements



\- Normal text: minimum 4.5:1.

\- Large text: minimum 3:1.

\- Meaningful UI components: minimum 3:1.



\## 2. Light-theme results



| Foreground | Background | Ratio | Normal text |

|---|---|---:|---|

| #6b6375 | #ffffff | 5.73:1 | Pass |

| #08060d | #ffffff | 20.15:1 | Pass |

| #666666 | #ffffff | 5.74:1 | Pass |

| #166534 | #dcfce7 | 6.49:1 | Pass |

| #991b1b | #fee2e2 | 6.80:1 | Pass |

| #92400e | #fef3c7 | 6.37:1 | Pass |

| #334155 | #e2e8f0 | 8.40:1 | Pass |

| #a638f5 | #ffffff | 4.66:1 | Pass |



\## 3. Dark-theme results



| Foreground | Background | Ratio | Normal text |

|---|---|---:|---|

| #9ca3af | #16171d | 7.04:1 | Pass |

| #f3f4f6 | #16171d | 16.25:1 | Pass |

| #a1a1aa | #16171d | 6.98:1 | Pass |

| #bbf7d0 | #14532d | 7.52:1 | Pass |

| #fecaca | #7f1d1d | 6.93:1 | Pass |

| #fde68a | #78350f | 7.28:1 | Pass |

| #e2e8f0 | #334155 | 8.40:1 | Pass |

| #c084fc | #16171d | 6.77:1 | Pass |



\## 4. Finding and recommendation



The light-theme accent `#a638f5` on white measures 4.66:1 and meets the 4.5:1 normal-text threshold.

The dark-theme accent `#c084fc` on `#16171d` measures 6.77:1 and meets the 4.5:1 normal-text threshold.

Full component-level contrast verification, including hover, focus, disabled and overlay states, remains outstanding.



\## 5. Scope and limitations



\- Ratios were calculated from the color tokens currently defined in `src/index.css`.

\- Status foreground/background pairs were checked together.

\- This is not a complete component-level contrast audit.

\- Other CSS colors, opacity combinations, hover states, borders, icons and overlays still require review.

\- No WCAG conformance claim is made from this partial audit.



\*\*Overall status: Initial token pairs checked; component-level review pending.\*\*

