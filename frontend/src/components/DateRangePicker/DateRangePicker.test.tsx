
import { fireEvent, render, screen, within } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import { axe } from 'vitest-axe';
import { DateRangePicker } from './DateRangePicker';


describe('DateRangePicker', () => {
    const initialValue = {
        from: '2026-11-14',
        to: '2026-11-20',
    };

    it('renders the current date range', () => {
        render(
            <DateRangePicker
                value={initialValue}
                onChange={vi.fn()}
                maxDate="2026-11-20"
            />,
        );

        expect(
            screen.getByRole('button', {
                name: /14 Nov 2026.*20 Nov 2026.*UTC/,
            }),
        ).toBeInTheDocument();
    });

    it('opens the date range dialog', () => {
        render(
            <DateRangePicker
                value={initialValue}
                onChange={vi.fn()}
                maxDate="2026-11-20"
            />,
        );

        fireEvent.click(screen.getByRole('button', { name: /14 Nov 2026/ }));

        expect(
            screen.getByRole('dialog', { name: 'Choose date range' }),
        ).toBeInTheDocument();

        expect(screen.getByText('Dates are in UTC.')).toBeInTheDocument();
    });

    it('closes the dialog when Cancel is clicked without changing the value', () => {
        const onChange = vi.fn();

        render(
            <DateRangePicker
                value={initialValue}
                onChange={onChange}
                maxDate="2026-11-20"
            />,
        );

        fireEvent.click(screen.getByRole('button', { name: /14 Nov 2026/ }));
        fireEvent.click(screen.getByRole('button', { name: 'Cancel' }));

        expect(onChange).not.toHaveBeenCalled();
        expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
    });

    it('returns focus to the trigger after closing', () => {
        render(
            <DateRangePicker
                value={initialValue}
                onChange={vi.fn()}
                maxDate="2026-11-20"
            />,
        );

        const trigger = screen.getByRole('button', { name: /14 Nov 2026/ });
        trigger.focus();

        fireEvent.click(trigger);
        fireEvent.click(screen.getByRole('button', { name: 'Cancel' }));

        expect(document.activeElement).toBe(trigger);
    });

    it('keeps keyboard focus inside the dialog', () => {
        render(
            <DateRangePicker
                value={initialValue}
                onChange={vi.fn()}
                maxDate="2026-11-20"
            />,
        );

        fireEvent.click(screen.getByRole('button', { name: /14 Nov 2026/ }));

        const dialog = screen.getByRole('dialog', {
            name: 'Choose date range',
        });
        const buttons = within(dialog).getAllByRole('button');

        const firstButton = buttons[0];
        const lastButton = buttons[buttons.length - 1];

        firstButton.focus();
        fireEvent.keyDown(firstButton, { key: 'Tab', shiftKey: true });

        expect(document.activeElement).toBe(lastButton);

        fireEvent.keyDown(lastButton, { key: 'Tab' });

        expect(document.activeElement).toBe(firstButton);
    });

    it('applies a selected preset only when Apply is clicked', () => {
        const onChange = vi.fn();

        render(
            <DateRangePicker
                value={initialValue}
                onChange={onChange}
                maxDate="2026-11-20"
            />,
        );

        fireEvent.click(screen.getByRole('button', { name: /14 Nov 2026/ }));
        fireEvent.click(screen.getByRole('button', { name: 'Last 7 days' }));

        expect(onChange).not.toHaveBeenCalled();

        fireEvent.click(screen.getByRole('button', { name: 'Apply' }));

        expect(onChange).toHaveBeenCalledWith({
            from: '2026-11-14',
            to: '2026-11-20',
        });
    });

    it('does not open when disabled', () => {
        render(
            <DateRangePicker
                value={initialValue}
                onChange={vi.fn()}
                maxDate="2026-11-20"
                disabled
            />,
        );

        expect(
            screen.getByRole('button', { name: /14 Nov 2026/ }),
        ).toBeDisabled();

        expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
    });

    it('rejects invalid date input without calling onChange', () => {
        const onChange = vi.fn();

        render(
            <DateRangePicker
                value={initialValue}
                onChange={onChange}
                maxDate="2026-11-20"
            />,
        );

        fireEvent.click(screen.getByRole('button', { name: /14 Nov 2026/ }));

        fireEvent.change(screen.getByLabelText('Start date'), {
            target: { value: '2026-02-30' },
        });

        fireEvent.click(screen.getByRole('button', { name: 'Apply' }));

        expect(screen.getByRole('alert')).toHaveTextContent(
            'Enter valid dates in YYYY-MM-DD format.',
        );
        expect(onChange).not.toHaveBeenCalled();
    });

    it('has no accessibility violations in the closed state', async () => {
        const { container } = render(
            <DateRangePicker
                value={initialValue}
                onChange={vi.fn()}
                maxDate="2026-11-20"
            />,
        );

        expect((await axe(container)).violations).toEqual([]);
    });

    it('has no accessibility violations in the open dialog state', async () => {
        const { container } = render(
            <DateRangePicker
                value={initialValue}
                onChange={vi.fn()}
                maxDate="2026-11-20"
            />,
        );

        fireEvent.click(screen.getByRole('button', { name: /14 Nov 2026/ }));

        expect((await axe(container)).violations).toEqual([]);
    });

    it('has no accessibility violations in the error state', async () => {
        const { container } = render(
            <DateRangePicker
                value={initialValue}
                onChange={vi.fn()}
                maxDate="2026-11-20"
                error="Please select a valid date range."
            />,
        );

        expect((await axe(container)).violations).toEqual([]);
    });
});
