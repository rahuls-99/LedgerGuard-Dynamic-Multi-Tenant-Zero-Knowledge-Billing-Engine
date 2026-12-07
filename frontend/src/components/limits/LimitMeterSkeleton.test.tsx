import { render, screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import { LimitMeterSkeleton } from './LimitMeterSkeleton';

describe('LimitMeterSkeleton', () => {
    it('renders the loading placeholder as decorative content', () => {
        const { container } = render(<LimitMeterSkeleton />);

        expect(container.firstChild).toHaveAttribute('aria-hidden', 'true');
        expect(screen.queryByRole('progressbar')).not.toBeInTheDocument();
    });
});
