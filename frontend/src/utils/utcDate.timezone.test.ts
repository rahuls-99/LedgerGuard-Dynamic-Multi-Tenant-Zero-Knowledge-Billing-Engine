
import { describe, expect, it } from 'vitest';
import {
    addDays,
    daysBetween,
    formatYmd,
    parseYmd,
} from './utcDate';

describe('UTC date calculations around DST transitions', () => {
    it('keeps consecutive dates correct around the March 2026 DST transition', () => {
        expect(addDays('2026-03-07', 1)).toBe('2026-03-08');
        expect(addDays('2026-03-08', 1)).toBe('2026-03-09');
        expect(daysBetween('2026-03-07', '2026-03-09')).toBe(2);
    });

    it('keeps consecutive dates correct around the November 2026 DST transition', () => {
        expect(addDays('2026-10-31', 1)).toBe('2026-11-01');
        expect(addDays('2026-11-01', 1)).toBe('2026-11-02');
        expect(daysBetween('2026-10-31', '2026-11-02')).toBe(2);
    });

    it('round-trips UTC dates consistently', () => {
        const dates = [
            '2026-03-08',
            '2026-11-01',
            '2028-02-29',
        ];

        for (const date of dates) {
            const timestamp = parseYmd(date);

            expect(timestamp).not.toBeNull();
            expect(formatYmd(timestamp!)).toBe(date);
        }
    });
});
