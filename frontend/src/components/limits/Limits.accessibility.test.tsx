import { render } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import { axe } from 'vitest-axe';
import LimitsDemo from './Limits.demo';

describe('Limits demo accessibility', () => {
    it('has no serious accessibility violations', async () => {
        const { container } = render(<LimitsDemo />);

        const results = await axe(container);

        expect(
            results.violations.filter(
                (violation) =>
                    violation.impact === 'serious' ||
                    violation.impact === 'critical',
            ),
        ).toEqual([]);
    });
});
