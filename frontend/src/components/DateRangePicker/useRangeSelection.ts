import { useCallback, useState } from 'react';
import { compareYmd } from '../../utils/utcDate';
import type { DateRangeValue } from './types';

export function useRangeSelection(initialValue: DateRangeValue) {
    const [selection, setSelection] = useState<DateRangeValue>(initialValue);
    const [selectingEnd, setSelectingEnd] = useState(false);

    const selectDate = useCallback((date: string) => {
        if (!selectingEnd) {
            setSelection({ from: date, to: date });
            setSelectingEnd(true);
            return;
        }

        const comparison = compareYmd(date, selection.from);

        if (comparison === null) return;

        setSelection(
            comparison < 0
                ? { from: date, to: selection.from }
                : { from: selection.from, to: date },
        );

        setSelectingEnd(false);
    }, [selectingEnd, selection.from]);

    const resetSelection = useCallback((value: DateRangeValue) => {
        setSelection(value);
        setSelectingEnd(false);
    }, []);

    return {
        selection,
        selectingEnd,
        selectDate,
        resetSelection,
    };
}