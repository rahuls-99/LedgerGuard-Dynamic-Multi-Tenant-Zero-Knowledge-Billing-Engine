import { act, renderHook } from '@testing-library/react';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { useAnnouncer } from './useAnnouncer';

describe('useAnnouncer', () => {
    beforeEach(() => {
        vi.useFakeTimers();
    });

    afterEach(() => {
        vi.runOnlyPendingTimers();
        vi.useRealTimers();
    });

    it('starts with an empty polite announcement', () => {
        const { result } = renderHook(() => useAnnouncer());

        expect(result.current.message).toBe('');
        expect(result.current.priority).toBe('polite');
    });

    it('announces a message politely by default', () => {
        const { result } = renderHook(() => useAnnouncer());

        act(() => {
            result.current.announce('New transaction received');
            vi.runAllTimers();
        });

        expect(result.current.message).toBe('New transaction received');
        expect(result.current.priority).toBe('polite');
    });

    it('supports assertive announcements', () => {
        const { result } = renderHook(() => useAnnouncer());

        act(() => {
            result.current.announce('Session expired', {
                priority: 'assertive',
            });
            vi.runAllTimers();
        });

        expect(result.current.message).toBe('Session expired');
        expect(result.current.priority).toBe('assertive');
    });

    it('supports delayed announcements', () => {
        const { result } = renderHook(() => useAnnouncer());

        act(() => {
            result.current.announce('Updates available', { delay: 500 });
        });

        expect(result.current.message).toBe('');

        act(() => {
            vi.advanceTimersByTime(500);
        });

        expect(result.current.message).toBe('Updates available');
    });

    it('replaces an earlier pending announcement', () => {
        const { result } = renderHook(() => useAnnouncer());

        act(() => {
            result.current.announce('First message', { delay: 500 });
            result.current.announce('Second message', { delay: 300 });
        });

        act(() => {
            vi.advanceTimersByTime(300);
        });

        expect(result.current.message).toBe('Second message');

        act(() => {
            vi.advanceTimersByTime(300);
        });

        expect(result.current.message).toBe('Second message');
    });

    it('clears the current announcement', () => {
        const { result } = renderHook(() => useAnnouncer());

        act(() => {
            result.current.announce('Temporary message');
            vi.runAllTimers();
        });

        act(() => {
            result.current.clearAnnouncement();
        });

        expect(result.current.message).toBe('');
    });

    it('cancels a pending announcement when cleared', () => {
        const { result } = renderHook(() => useAnnouncer());

        act(() => {
            result.current.announce('Pending message', { delay: 500 });
            result.current.clearAnnouncement();
        });

        act(() => {
            vi.advanceTimersByTime(500);
        });

        expect(result.current.message).toBe('');
    });
});
