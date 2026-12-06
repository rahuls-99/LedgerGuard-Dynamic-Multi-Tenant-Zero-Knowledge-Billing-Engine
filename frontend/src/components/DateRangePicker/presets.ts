import {
    addDays,
    endOfMonthUtc,
    startOfMonthUtc,
} from '../../utils/utcDate';

import type { DateRangeValue, PresetId } from './types';

export type DateRangePreset = {
    id: PresetId;
    label: string;
    getRange: (maxDate: string) => DateRangeValue | null;
};

export const DATE_RANGE_PRESETS: DateRangePreset[] = [
    {
        id: 'last7Days',
        label: 'Last 7 days',
        getRange: (maxDate) => {
            const from = addDays(maxDate, -6);
            return from ? { from, to: maxDate } : null;
        },
    },
    {
        id: 'last30Days',
        label: 'Last 30 days',
        getRange: (maxDate) => {
            const from = addDays(maxDate, -29);
            return from ? { from, to: maxDate } : null;
        },
    },
    {
        id: 'thisMonth',
        label: 'This month',
        getRange: (maxDate) => {
            const from = startOfMonthUtc(maxDate);
            return from ? { from, to: maxDate } : null;
        },
    },
    {
        id: 'lastMonth',
        label: 'Last month',
        getRange: (maxDate) => {
            const previousMonth = addDays(
                startOfMonthUtc(maxDate) ?? maxDate,
                -1,
            );

            if (!previousMonth) return null;

            const from = startOfMonthUtc(previousMonth);
            const to = endOfMonthUtc(previousMonth);

            return from && to ? { from, to } : null;
        },
    },
];