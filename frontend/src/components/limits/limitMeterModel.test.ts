import { describe, it, expect } from 'vitest';
import {
    validatePercentValue,
    buildSummary,
    type LimitMeterSummaryProps,
} from './limitMeterModel';

describe('validatePercentValue', () => {
    it.each(['0', '73.81', '111.11', '100'])(
        'accepts valid percentage %s',
        (value) => {
            expect(validatePercentValue(value)).toBe(true);
        }
    );

    it.each(['', 'NaN', '-1', '1e3', '12.345', ' 5'])(
        'rejects invalid percentage %s',
        (value) => {
            expect(validatePercentValue(value)).toBe(false);
        }
    );

    it('does not throw for non-string values', () => {
        expect(() => validatePercentValue(null)).not.toThrow();
        expect(() => validatePercentValue(undefined)).not.toThrow();
        expect(() => validatePercentValue(75)).not.toThrow();
    });
});

describe('buildSummary', () => {
    const defaultProps: LimitMeterSummaryProps = {
        label: 'Monthly billing',
        usedLabel: '?8,000',
        limitLabel: '?10,000',
        remainingLabel: '?2,000',
        percentLabel: '80%',
        percentValue: '80',
        status: 'WARNING',
        enforced: true,
        periodLabel: 'This month',
    };

    it('includes the supplied summary information', () => {
        const summary = buildSummary(defaultProps);

        expect(summary).toContain('Monthly billing');
        expect(summary).toContain('Used: ?8,000');
        expect(summary).toContain('Limit: ?10,000');
        expect(summary).toContain('Remaining: ?2,000');
        expect(summary).toContain('80%');
        expect(summary).toContain('WARNING');
        expect(summary).toContain('This month');
    });

    it('includes the blocked message when blocking is true', () => {
        const summary = buildSummary({
            ...defaultProps,
            blocking: true,
        });

        expect(summary).toContain('Charges blocked');
    });

    it('omits missing optional values', () => {
        const summary = buildSummary({
            ...defaultProps,
            remainingLabel: undefined,
        });

        expect(summary).not.toContain('Remaining:');
        expect(summary).not.toContain('undefined');
    });
});
