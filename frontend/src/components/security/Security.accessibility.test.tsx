
import { render } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import { axe } from 'vitest-axe';
import SecurityDemo from './Security.demo';

describe('Security demo accessibility', () => {
    it('has no serious or critical accessibility violations', async () => {
        const { container } = render(<SecurityDemo />);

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

