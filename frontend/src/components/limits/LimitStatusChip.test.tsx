import { describe, it, expect } from 'vitest';
import { render, screen } from '@testing-library/react';
import { LimitStatusChip } from './LimitStatusChip';

describe('LimitStatusChip', () => {
    it.each([
        ['OK', 'OK'],
        ['WARNING', 'Warning'],
        ['EXCEEDED', 'Limit exceeded'],
    ] as const)('renders the %s status', (status, label) => {
        render(<LimitStatusChip status={status} />);

        expect(screen.getByText(label)).toBeInTheDocument();
    });

    it('overrides the displayed status when blocking', () => {
        render(<LimitStatusChip status="WARNING" blocking />);

        expect(screen.getByText('Limit reached')).toBeInTheDocument();
        expect(screen.queryByText('Warning')).toBeNull();
    });
});
