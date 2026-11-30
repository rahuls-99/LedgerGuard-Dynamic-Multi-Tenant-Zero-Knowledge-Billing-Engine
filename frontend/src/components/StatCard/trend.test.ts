import { describe, it, expect } from 'vitest';
import { getTrend } from './trend';

describe('getTrend', () => {
    it('identifies positive values as up', () => {
        expect(getTrend('12.5')).toEqual({
            direction: 'up',
            displayValue: '+12.5%',
        });
    });

    it('identifies negative values as down', () => {
        expect(getTrend('-8.2')).toEqual({
            direction: 'down',
            displayValue: '\u22128.2%',
        });
    });

    it('identifies zero as flat', () => {
        expect(getTrend('0.00')).toEqual({
            direction: 'flat',
            displayValue: '0%',
        });
    });

    it('handles null as unavailable', () => {
        expect(getTrend(null).direction).toBe('unavailable');
    });

    it('handles undefined as unavailable', () => {
        expect(getTrend(undefined).direction).toBe('unavailable');
    });

    it('handles empty strings as unavailable', () => {
        expect(getTrend('').direction).toBe('unavailable');
    });

    it('handles invalid strings as unavailable', () => {
        expect(getTrend('abc').direction).toBe('unavailable');
    });
});