
import { render, screen } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import { CalendarGrid } from './CalendarGrid';

describe('CalendarGrid', () => {
    const defaultProps = {
        month: '2026-11-01',
        selection: {
            from: '2026-11-10',
            to: '2026-11-15',
        },
        maxDate: '2026-11-20',
        maxRangeDays: 366,
        selectingEnd: false,
        focusedDate: '2026-11-10',
        onSelect: vi.fn(),
        onFocusDate: vi.fn(),
    };

    it('renders all dates in November 2026', () => {
        render(<CalendarGrid {...defaultProps} />);

        expect(
            screen.getByRole('button', { name: '1 Nov 2026' }),
        ).toBeInTheDocument();

        expect(
            screen.getByRole('button', { name: '30 Nov 2026' }),
        ).toBeInTheDocument();
    });

    it('renders weekdays starting with Monday', () => {
        render(<CalendarGrid {...defaultProps} />);

        const weekdays = screen.getAllByText(
            /^(Mon|Tue|Wed|Thu|Fri|Sat|Sun)$/,
        );

        expect(weekdays.map((day) => day.textContent)).toEqual([
            'Mon',
            'Tue',
            'Wed',
            'Thu',
            'Fri',
            'Sat',
            'Sun',
        ]);
    });

    it('marks the selected range dates', () => {
        render(<CalendarGrid {...defaultProps} />);

        expect(
            screen.getByRole('button', { name: '10 Nov 2026' }),
        ).toHaveClass('drp-date-start');

        expect(
            screen.getByRole('button', { name: '15 Nov 2026' }),
        ).toHaveClass('drp-date-end');

        expect(
            screen.getByRole('button', { name: '12 Nov 2026' }),
        ).toHaveClass('drp-date-in-range');
    });

    it('disables dates after maxDate', () => {
        render(<CalendarGrid {...defaultProps} />);

        expect(
            screen.getByRole('button', { name: '21 Nov 2026' }),
        ).toBeDisabled();

        expect(
            screen.getByRole('button', { name: '20 Nov 2026' }),
        ).toBeEnabled();
    });

    it('disables dates before minDate', () => {
        render(
            <CalendarGrid
                {...defaultProps}
                minDate="2026-11-05"
            />,
        );

        expect(
            screen.getByRole('button', { name: '4 Nov 2026' }),
        ).toBeDisabled();

        expect(
            screen.getByRole('button', { name: '5 Nov 2026' }),
        ).toBeEnabled();
    });

    it('disables dates that exceed maxRangeDays when selecting an end date', () => {
        render(
            <CalendarGrid
                {...defaultProps}
                selection={{
                    from: '2026-11-10',
                    to: '2026-11-10',
                }}
                selectingEnd
                maxRangeDays={3}
            />,
        );

        expect(
            screen.getByRole('button', { name: '12 Nov 2026' }),
        ).toBeEnabled();

        expect(
            screen.getByRole('button', { name: '13 Nov 2026' }),
        ).toBeDisabled();
    });

    it('gives the focused date the only tab stop', () => {
        render(<CalendarGrid {...defaultProps} />);

        expect(
            screen.getByRole('button', { name: '10 Nov 2026' }),
        ).toHaveAttribute('tabindex', '0');

        expect(
            screen.getByRole('button', { name: '11 Nov 2026' }),
        ).toHaveAttribute('tabindex', '-1');
    });
});
