
import { describe, expect, it } from 'vitest';
import { DATE_RANGE_PRESETS } from './presets';

describe('Date range presets', () => {
    const getPreset = (id: string) =>
        DATE_RANGE_PRESETS.find((preset) => preset.id === id);

    const maxDate = '2026-11-20';

    it('calculates the last 7 days', () => {
        expect(getPreset('last7Days')?.getRange(maxDate)).toEqual({
            from: '2026-11-14',
            to: '2026-11-20',
        });
    });

    it('calculates the last 30 days', () => {
        expect(getPreset('last30Days')?.getRange(maxDate)).toEqual({
            from: '2026-10-22',
            to: '2026-11-20',
        });
    });

    it('calculates the current month', () => {
        expect(getPreset('thisMonth')?.getRange(maxDate)).toEqual({
            from: '2026-11-01',
            to: '2026-11-20',
        });
    });

    it('calculates the previous month', () => {
        expect(getPreset('lastMonth')?.getRange(maxDate)).toEqual({
            from: '2026-10-01',
            to: '2026-10-31',
        });
    });

    it('handles a year boundary for the previous month', () => {
        expect(getPreset('lastMonth')?.getRange('2027-01-15')).toEqual({
            from: '2026-12-01',
            to: '2026-12-31',
        });
    });
});
