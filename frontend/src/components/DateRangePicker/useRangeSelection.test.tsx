
import { act, renderHook } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import { useRangeSelection } from './useRangeSelection';

describe('useRangeSelection', () => {
    const initialValue = {
        from: '2026-11-14',
        to: '2026-11-20',
    };

    it('starts a new selection on the first click', () => {
        const { result } = renderHook(() =>
            useRangeSelection(initialValue),
        );

        act(() => {
            result.current.selectDate('2026-11-10');
        });

        expect(result.current.selection).toEqual({
            from: '2026-11-10',
            to: '2026-11-10',
        });
        expect(result.current.selectingEnd).toBe(true);
    });

    it('completes the range on the second click', () => {
        const { result } = renderHook(() =>
            useRangeSelection(initialValue),
        );

        act(() => {
            result.current.selectDate('2026-11-10');
        });

        act(() => {
            result.current.selectDate('2026-11-15');
        });

        expect(result.current.selection).toEqual({
            from: '2026-11-10',
            to: '2026-11-15',
        });
        expect(result.current.selectingEnd).toBe(false);
    });

    it('swaps dates when the end date is earlier', () => {
        const { result } = renderHook(() =>
            useRangeSelection(initialValue),
        );

        act(() => {
            result.current.selectDate('2026-11-20');
        });

        act(() => {
            result.current.selectDate('2026-11-10');
        });

        expect(result.current.selection).toEqual({
            from: '2026-11-10',
            to: '2026-11-20',
        });
    });

    it('supports a one-day range', () => {
        const { result } = renderHook(() =>
            useRangeSelection(initialValue),
        );

        act(() => {
            result.current.selectDate('2026-11-15');
        });

        act(() => {
            result.current.selectDate('2026-11-15');
        });

        expect(result.current.selection).toEqual({
            from: '2026-11-15',
            to: '2026-11-15',
        });
    });

    it('resets the selection to a supplied range', () => {
        const { result } = renderHook(() =>
            useRangeSelection(initialValue),
        );

        act(() => {
            result.current.selectDate('2026-11-10');
        });

        act(() => {
            result.current.resetSelection({
                from: '2026-10-01',
                to: '2026-10-31',
            });
        });

        expect(result.current.selection).toEqual({
            from: '2026-10-01',
            to: '2026-10-31',
        });
        expect(result.current.selectingEnd).toBe(false);
    });
});
