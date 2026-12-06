
import { useEffect, useRef } from 'react';

import {
    addDays,
    compareYmd,
    endOfMonthUtc,
    formatYmdDisplay,
    inclusiveDaysBetween,
    startOfMonthUtc,
    weekdayMon0,
} from '../../utils/utcDate';

import type { DateRangeValue } from './types';

type CalendarGridProps = {
    month: string;
    selection: DateRangeValue;
    minDate?: string;
    maxDate: string;
    maxRangeDays: number;
    selectingEnd: boolean;
    focusedDate: string;
    onSelect: (date: string) => void;
    onFocusDate: (date: string) => void;
};

const WEEKDAYS = ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'];

export function CalendarGrid({
    month,
    selection,
    minDate,
    maxDate,
    maxRangeDays,
    selectingEnd,
    focusedDate,
    onSelect,
    onFocusDate,
}: CalendarGridProps) {
    const dateButtonRefs = useRef<Map<string, HTMLButtonElement>>(new Map());

    const firstDay = startOfMonthUtc(month);
    const lastDay = endOfMonthUtc(month);

    useEffect(() => {
        const focusedButton = dateButtonRefs.current.get(focusedDate);

        if (focusedButton && document.activeElement !== focusedButton) {
            focusedButton.focus();
        }
    }, [focusedDate, month]);

    if (!firstDay || !lastDay) return null;

    const offset = weekdayMon0(firstDay) ?? 0;
    const daysInMonth = Number(lastDay.slice(8, 10));

    const dates: (string | null)[] = Array.from(
        { length: offset },
        () => null,
    );

    for (let day = 0; day < daysInMonth; day += 1) {
        dates.push(addDays(firstDay, day));
    }

    const isDisabled = (date: string) => {
        if (compareYmd(date, maxDate) === 1) return true;
        if (minDate && compareYmd(date, minDate) === -1) return true;

        if (selectingEnd) {
            const rangeLength = inclusiveDaysBetween(selection.from, date);

            if (rangeLength === null || rangeLength > maxRangeDays) {
                return true;
            }
        }

        return false;
    };

    return (
        <div
            className="drp-calendar-grid"
            role="group"
            aria-label="Calendar dates"
        >
            {WEEKDAYS.map((weekday) => (
                <div
                    className="drp-weekday"
                    key={weekday}
                    aria-hidden="true"
                >
                    {weekday}
                </div>
            ))}

            {dates.map((date, index) => {
                if (!date) {
                    return (
                        <span
                            className="drp-calendar-blank"
                            key={`blank-${index}`}
                            aria-hidden="true"
                        />
                    );
                }

                const isStart = date === selection.from;
                const isEnd = date === selection.to;

                const inRange =
                    compareYmd(date, selection.from) !== -1 &&
                    compareYmd(date, selection.to) !== 1;

                const disabled = isDisabled(date);

                return (
                    <button
                        key={date}
                        ref={(element) => {
                            if (element) {
                                dateButtonRefs.current.set(date, element);
                            } else {
                                dateButtonRefs.current.delete(date);
                            }
                        }}
                        type="button"
                        className={[
                            'drp-date',
                            inRange ? 'drp-date-in-range' : '',
                            isStart ? 'drp-date-start' : '',
                            isEnd ? 'drp-date-end' : '',
                        ]
                            .filter(Boolean)
                            .join(' ')}
                        disabled={disabled}
                        aria-label={formatYmdDisplay(date) ?? date}
                        aria-pressed={isStart || isEnd}
                        tabIndex={focusedDate === date ? 0 : -1}
                        onFocus={() => onFocusDate(date)}
                        onClick={() => onSelect(date)}
                    >
                        {Number(date.slice(8, 10))}
                    </button>
                );
            })}
        </div>
    );
}
