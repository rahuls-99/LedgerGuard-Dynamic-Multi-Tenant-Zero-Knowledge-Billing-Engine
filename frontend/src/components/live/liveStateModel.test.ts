import { describe, expect, it } from 'vitest';
import {
    LIVE_STATE_MODEL,
    getLiveStateInfo,
    type LiveState,
} from './liveStateModel';

const expectedStates: LiveState[] = [
    'live',
    'connecting',
    'reconnecting',
    'paused',
    'offline',
    'limited',
    'unauthorized',
    'failed',
    'disabled',
];

describe('liveStateModel', () => {
    it('defines all nine live states', () => {
        expect(Object.keys(LIVE_STATE_MODEL).sort()).toEqual(
            [...expectedStates].sort(),
        );
    });

    it('provides a non-empty label, description, tone and icon for every state', () => {
        expectedStates.forEach((state) => {
            const info = getLiveStateInfo(state);

            expect(info.label.length).toBeGreaterThan(0);
            expect(info.description.length).toBeGreaterThan(0);
            expect(info.tone).toMatch(/^(success|neutral|warning|danger)$/);
            expect(info.icon.length).toBeGreaterThan(0);
        });
    });

    it('uses unique labels for all states', () => {
        const labels = expectedStates.map(
            (state) => getLiveStateInfo(state).label,
        );

        expect(new Set(labels).size).toBe(expectedStates.length);
    });

    it('uses unique icons for all states', () => {
        const icons = expectedStates.map(
            (state) => getLiveStateInfo(state).icon,
        );

        expect(new Set(icons).size).toBe(expectedStates.length);
    });

    it('returns the correct information for the live state', () => {
        expect(getLiveStateInfo('live')).toEqual({
            label: 'Live',
            description: 'Live updates are active. Numbers update automatically.',
            tone: 'success',
            icon: 'check-circle',
        });
    });

    it('returns danger tone for failed and unauthorized states', () => {
        expect(getLiveStateInfo('failed').tone).toBe('danger');
        expect(getLiveStateInfo('unauthorized').tone).toBe('danger');
    });
});
