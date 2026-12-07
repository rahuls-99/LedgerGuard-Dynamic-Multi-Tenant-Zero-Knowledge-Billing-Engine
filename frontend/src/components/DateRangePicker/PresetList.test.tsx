
import { render, screen, fireEvent } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import { PresetList } from './PresetList';
import type { PresetId } from './types';

describe('PresetList', () => {
    const defaultProps = {
        maxDate: '2026-11-20',
        maxRangeDays: 366,
        enabledPresets: [
            'last7Days',
            'last30Days',
            'thisMonth',
            'lastMonth',
        ] as PresetId[],
        selectedPreset: null,
        onSelect: vi.fn(),
    };

    it('renders all enabled presets', () => {
        render(<PresetList {...defaultProps} />);

        expect(screen.getByRole('button', { name: 'Last 7 days' })).toBeInTheDocument();
        expect(screen.getByRole('button', { name: 'Last 30 days' })).toBeInTheDocument();
        expect(screen.getByRole('button', { name: 'This month' })).toBeInTheDocument();
        expect(screen.getByRole('button', { name: 'Last month' })).toBeInTheDocument();
    });

    it('highlights the selected preset', () => {
        render(
            <PresetList
                {...defaultProps}
                selectedPreset="last7Days"
            />,
        );

        expect(
            screen.getByRole('button', { name: 'Last 7 days' }),
        ).toHaveClass('drp-preset-active');

        expect(
            screen.getByRole('button', { name: 'Last 7 days' }),
        ).toHaveAttribute('aria-pressed', 'true');
    });

    it('renders only the configured presets', () => {
        render(
            <PresetList
                {...defaultProps}
                enabledPresets={['last7Days', 'thisMonth']}
            />,
        );

        expect(screen.getByRole('button', { name: 'Last 7 days' })).toBeInTheDocument();
        expect(screen.getByRole('button', { name: 'This month' })).toBeInTheDocument();
        expect(screen.queryByRole('button', { name: 'Last 30 days' })).not.toBeInTheDocument();
        expect(screen.queryByRole('button', { name: 'Last month' })).not.toBeInTheDocument();
    });

    it('disables presets that exceed maxRangeDays', () => {
        render(
            <PresetList
                {...defaultProps}
                maxRangeDays={7}
            />,
        );

        expect(screen.getByRole('button', { name: 'Last 7 days' })).toBeEnabled();
        expect(screen.getByRole('button', { name: 'Last 30 days' })).toBeDisabled();
    });

    it('calls onSelect with the selected preset range', () => {
        const onSelect = vi.fn();

        render(
            <PresetList
                {...defaultProps}
                onSelect={onSelect}
            />,
        );

        fireEvent.click(screen.getByRole('button', { name: 'Last 7 days' }));

        expect(onSelect).toHaveBeenCalledWith(
            {
                from: '2026-11-14',
                to: '2026-11-20',
            },
            'last7Days',
        );
    });
});
