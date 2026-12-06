
import { describe, expect, it } from 'vitest';
import {
    addDays,
    addMonths,
    compareYmd,
    daysBetween,
    endOfMonthUtc,
    formatYmd,
    formatYmdDisplay,
    inclusiveDaysBetween,
    isLeapYear,
    parseYmd,
    startOfMonthUtc,
    weekdayMon0,
} from './utcDate';

describe('UTC date utilities', () => {
    it('accepts valid dates and rejects invalid dates', () => {
        expect(parseYmd('2026-02-28')).not.toBeNull();
        expect(parseYmd('2026-02-30')).toBeNull();
        expect(parseYmd('2027-02-29')).toBeNull();
        expect(parseYmd('2028-02-29')).not.toBeNull();
        expect(parseYmd('2026-2-03')).toBeNull();
        expect(parseYmd('not-a-date')).toBeNull();
    });

    it('supports four-digit years below 0100', () => {
        expect(parseYmd('0026-01-15')).not.toBeNull();
        expect(formatYmd(parseYmd('0026-01-15')!)).toBe('0026-01-15');
        expect(addDays('0026-01-31', 1)).toBe('0026-02-01');
        expect(startOfMonthUtc('0026-02-15')).toBe('0026-02-01');
        expect(endOfMonthUtc('0026-02-15')).toBe('0026-02-28');
    });

    it('formats timestamps as UTC calendar dates', () => {
        const timestamp = parseYmd('2026-11-30')!;
        expect(formatYmd(timestamp)).toBe('2026-11-30');
    });

    it('adds calendar days across month and year boundaries', () => {
        expect(addDays('2026-12-31', 1)).toBe('2027-01-01');
        expect(addDays('2026-03-01', -1)).toBe('2026-02-28');
        expect(addDays('2028-02-28', 1)).toBe('2028-02-29');
    });

    it('calculates signed and inclusive day differences', () => {
        expect(daysBetween('2026-11-14', '2026-11-20')).toBe(6);
        expect(daysBetween('2026-11-20', '2026-11-14')).toBe(-6);
        expect(inclusiveDaysBetween('2026-11-14', '2026-11-20')).toBe(7);
        expect(inclusiveDaysBetween('2026-11-20', '2026-11-14')).toBe(7);
        expect(daysBetween('invalid', '2026-11-20')).toBeNull();
    });

    it('finds the first and last days of a month', () => {
        expect(startOfMonthUtc('2026-11-20')).toBe('2026-11-01');
        expect(endOfMonthUtc('2026-11-20')).toBe('2026-11-30');
        expect(endOfMonthUtc('2028-02-10')).toBe('2028-02-29');
    });

    it('adds months and clamps to the last valid day', () => {
        expect(addMonths('2026-12-15', 1)).toBe('2027-01-15');
        expect(addMonths('2026-01-31', 1)).toBe('2026-02-28');
        expect(addMonths('2028-01-31', 1)).toBe('2028-02-29');
        expect(addMonths('2026-03-31', -1)).toBe('2026-02-28');
    });

    it('uses Monday as weekday zero', () => {
        expect(weekdayMon0('2026-11-30')).toBe(0);
        expect(weekdayMon0('2026-11-29')).toBe(6);
        expect(weekdayMon0('2026-11-01')).toBe(6);
    });

    it('compares valid YYYY-MM-DD dates', () => {
        expect(compareYmd('2026-01-01', '2026-01-02')).toBe(-1);
        expect(compareYmd('2026-01-02', '2026-01-02')).toBe(0);
        expect(compareYmd('2026-01-03', '2026-01-02')).toBe(1);
        expect(compareYmd('invalid', '2026-01-02')).toBeNull();
    });

    it('checks Gregorian leap years', () => {
        expect(isLeapYear(2028)).toBe(true);
        expect(isLeapYear(2026)).toBe(false);
        expect(isLeapYear(1900)).toBe(false);
        expect(isLeapYear(2000)).toBe(true);
    });

    it('formats display dates explicitly in UTC', () => {
        expect(formatYmdDisplay('2026-11-30')).toBe('30 Nov 2026');
        expect(formatYmdDisplay('invalid')).toBeNull();
    });
});
