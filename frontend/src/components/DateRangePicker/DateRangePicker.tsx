import { useEffect, useId, useRef, useState } from 'react';
import type { KeyboardEvent } from 'react';
import { createPortal } from 'react-dom';

import {
    addDays,
    addMonths,
    compareYmd,
    formatYmdDisplay,
    inclusiveDaysBetween,
    parseYmd,
    startOfMonthUtc,
    weekdayMon0,
} from '../../utils/utcDate';

import { CalendarGrid } from './CalendarGrid';
import { PresetList } from './PresetList';
import { useRangeSelection } from './useRangeSelection';
import type {
    DateRangePickerProps,
    DateRangeValue,
    PresetId,
} from './types';

import './DateRangePicker.css';

function getMonthStart(date: string): string {
    return startOfMonthUtc(date) ?? date;
}

export function DateRangePicker({
    value,
    onChange,
    maxDate,
    minDate,
    maxRangeDays = 366,
    presets = ['last7Days', 'last30Days', 'thisMonth', 'lastMonth'],
    disabled = false,
    label = 'Date range',
    error,
}: DateRangePickerProps) {
    const id = useId();

    const triggerRef = useRef<HTMLButtonElement>(null);
    const dialogRef = useRef<HTMLDivElement>(null);
    const wasOpenRef = useRef(false);

    const [open, setOpen] = useState(false);

    const [month, setMonth] = useState<string>(
        () => getMonthStart(value.from),
    );

    const [focusedDate, setFocusedDate] = useState(value.from);

    const [selectedPreset, setSelectedPreset] =
        useState<PresetId | null>(null);

    const [startInput, setStartInput] = useState(value.from);
    const [endInput, setEndInput] = useState(value.to);
    const [inputError, setInputError] = useState('');

    const {
        selection,
        selectingEnd,
        selectDate,
        resetSelection,
    } = useRangeSelection(value);

    const closeDialog = () => {
        setOpen(false);
        setInputError('');
    };

    const openDialog = () => {
        resetSelection(value);
        setStartInput(value.from);
        setEndInput(value.to);
        setMonth(getMonthStart(value.from));
        setFocusedDate(value.from);
        setSelectedPreset(null);
        setInputError('');
        setOpen(true);
    };

    // Handle Escape key.
    useEffect(() => {
        if (!open) return;

        const handleEscape = (event: globalThis.KeyboardEvent) => {
            if (event.key === 'Escape') {
                event.preventDefault();
                closeDialog();
            }
        };

        document.addEventListener('keydown', handleEscape);

        return () => {
            document.removeEventListener('keydown', handleEscape);
        };
    }, [open]);

    // Make the application background inert while the dialog is open.
    useEffect(() => {
        const root = document.getElementById('root');

        if (!root) return;

        const previousInert = root.inert;

        if (open) {
            root.inert = true;
        }

        return () => {
            root.inert = previousInert;
        };
    }, [open]);

    // Manage initial focus and return focus after closing.
    useEffect(() => {
        if (open) {
            const firstButton =
                dialogRef.current?.querySelector<HTMLButtonElement>(
                    'button:not([disabled])',
                );

            firstButton?.focus();
        } else if (wasOpenRef.current) {
            triggerRef.current?.focus();
        }

        wasOpenRef.current = open;
    }, [open]);

    const handleCalendarSelect = (date: string) => {
        selectDate(date);
        setSelectedPreset(null);

        if (!selectingEnd) {
            setStartInput(date);
            setEndInput(date);
        } else {
            const comparison = compareYmd(date, selection.from);

            if (comparison !== null && comparison < 0) {
                setStartInput(date);
                setEndInput(selection.from);
            } else {
                setStartInput(selection.from);
                setEndInput(date);
            }
        }

        setInputError('');
    };

    const handlePresetSelect = (
        range: DateRangeValue,
        presetId: PresetId,
    ) => {
        resetSelection(range);
        setStartInput(range.from);
        setEndInput(range.to);
        setSelectedPreset(presetId);
        setFocusedDate(range.from);
        setMonth(getMonthStart(range.from));
        setInputError('');
    };

    const handleCalendarKeyDown = (
        event: KeyboardEvent<HTMLDivElement>,
    ) => {
        if (event.key === 'Tab') {
            const focusable =
                dialogRef.current?.querySelectorAll<HTMLElement>(
                    'button:not([disabled]):not([tabindex="-1"]), input:not([disabled]), select:not([disabled]), textarea:not([disabled]), [tabindex="0"]',
                );

            if (!focusable || focusable.length === 0) return;

            const first = focusable[0];
            const last = focusable[focusable.length - 1];

            if (event.shiftKey && document.activeElement === first) {
                event.preventDefault();
                last.focus();
            } else if (
                !event.shiftKey &&
                document.activeElement === last
            ) {
                event.preventDefault();
                first.focus();
            }

            return;
        }

        let nextDate: string | null = null;

        switch (event.key) {
            case 'ArrowLeft':
                nextDate = addDays(focusedDate, -1);
                break;

            case 'ArrowRight':
                nextDate = addDays(focusedDate, 1);
                break;

            case 'ArrowUp':
                nextDate = addDays(focusedDate, -7);
                break;

            case 'ArrowDown':
                nextDate = addDays(focusedDate, 7);
                break;

            case 'Home': {
                const weekday = weekdayMon0(focusedDate);

                if (weekday === null) return;

                nextDate = addDays(focusedDate, -weekday);
                break;
            }

            case 'End': {
                const weekday = weekdayMon0(focusedDate);

                if (weekday === null) return;

                nextDate = addDays(focusedDate, 6 - weekday);
                break;
            }

            case 'PageUp':
                nextDate = addMonths(focusedDate, -1);
                break;

            case 'PageDown':
                nextDate = addMonths(focusedDate, 1);
                break;

            default:
                return;
        }

        event.preventDefault();

        if (nextDate === null) return;

        if (compareYmd(nextDate, maxDate) === 1) return;

        if (minDate && compareYmd(nextDate, minDate) === -1) {
            return;
        }

        setFocusedDate(nextDate);
        setMonth(getMonthStart(nextDate));
    };

    const handleApply = () => {
        const parsedStart = parseYmd(startInput);
        const parsedEnd = parseYmd(endInput);

        if (!parsedStart || !parsedEnd) {
            setInputError(
                'Enter valid dates in YYYY-MM-DD format.',
            );
            return;
        }

        const order = compareYmd(startInput, endInput);

        if (order === null || order > 0) {
            setInputError(
                'Start date must be before or equal to end date.',
            );
            return;
        }

        if (minDate && compareYmd(startInput, minDate) === -1) {
            setInputError(
                'The selected range is before the minimum date.',
            );
            return;
        }

        if (compareYmd(endInput, maxDate) === 1) {
            setInputError(
                'The selected range is after the maximum date.',
            );
            return;
        }

        const rangeDays = inclusiveDaysBetween(
            startInput,
            endInput,
        );

        if (rangeDays === null || rangeDays > maxRangeDays) {
            setInputError(
                `The selected range cannot exceed ${maxRangeDays} days.`,
            );
            return;
        }

        const nextValue = {
            from: startInput,
            to: endInput,
        };

        onChange(nextValue);
        closeDialog();
    };

    const handleStartInputChange = (nextValue: string) => {
        setStartInput(nextValue);
        setSelectedPreset(null);
        setInputError('');
    };

    const handleEndInputChange = (nextValue: string) => {
        setEndInput(nextValue);
        setSelectedPreset(null);
        setInputError('');
    };

    const handlePreviousMonth = () => {
        const previousMonth = addMonths(month, -1);

        if (previousMonth !== null) {
            setMonth(previousMonth);
        }
    };

    const handleNextMonth = () => {
        const nextMonth = addMonths(month, 1);

        if (nextMonth !== null) {
            setMonth(nextMonth);
        }
    };

    const todayLabel = `Today (UTC): ${maxDate}`;

    return (
        <>
            <div className="drp-container">
                <span className="drp-label">{label}</span>

                <button
                    ref={triggerRef}
                    id={`${id}-trigger`}
                    type="button"
                    className="drp-trigger"
                    aria-haspopup="dialog"
                    aria-expanded={open}
                    disabled={disabled}
                    onClick={openDialog}
                >
                    {formatYmdDisplay(value.from)}
                    {' – '}
                    {formatYmdDisplay(value.to)}
                    {' (UTC)'}
                </button>

                {error && (
                    <p className="drp-error" role="alert">
                        {error}
                    </p>
                )}
            </div>

            {open &&
                createPortal(
                    <div
                        className="drp-backdrop"
                        onMouseDown={(event) => {
                            if (
                                event.target === event.currentTarget
                            ) {
                                closeDialog();
                            }
                        }}
                    >
                        <div
                            ref={dialogRef}
                            className="drp-dialog"
                            role="dialog"
                            aria-modal="true"
                            aria-labelledby={`${id}-dialog-title`}
                            onKeyDown={handleCalendarKeyDown}
                        >
                            <div className="drp-header">
                                <h2 id={`${id}-dialog-title`}>
                                    Choose date range
                                </h2>

                                <button
                                    type="button"
                                    aria-label="Close date range picker"
                                    onClick={closeDialog}
                                >
                                    ×
                                </button>
                            </div>

                            <p className="drp-today">
                                Dates are in UTC.
                            </p>

                            <p className="drp-today">
                                {todayLabel}
                            </p>

                            <PresetList
                                maxDate={maxDate}
                                maxRangeDays={maxRangeDays}
                                enabledPresets={presets}
                                selectedPreset={selectedPreset}
                                onSelect={handlePresetSelect}
                            />

                            <div className="drp-month-navigation">
                                <button
                                    type="button"
                                    aria-label="Previous month"
                                    onClick={handlePreviousMonth}
                                >
                                    Previous
                                </button>

                                <span>
                                    {formatYmdDisplay(
                                        getMonthStart(month),
                                    )}
                                </span>

                                <button
                                    type="button"
                                    aria-label="Next month"
                                    onClick={handleNextMonth}
                                >
                                    Next
                                </button>
                            </div>

                            <CalendarGrid
                                month={month}
                                selection={selection}
                                minDate={minDate}
                                maxDate={maxDate}
                                maxRangeDays={maxRangeDays}
                                selectingEnd={selectingEnd}
                                focusedDate={focusedDate}
                                onSelect={handleCalendarSelect}
                                onFocusDate={setFocusedDate}
                            />

                            <div className="drp-inputs">
                                <div>
                                    <label htmlFor={`${id}-start`}>
                                        Start date
                                    </label>

                                    <input
                                        id={`${id}-start`}
                                        type="text"
                                        value={startInput}
                                        placeholder="YYYY-MM-DD"
                                        onChange={(event) =>
                                            handleStartInputChange(
                                                event.target.value,
                                            )
                                        }
                                        aria-invalid={Boolean(inputError)}
                                    />
                                </div>

                                <div>
                                    <label htmlFor={`${id}-end`}>
                                        End date
                                    </label>

                                    <input
                                        id={`${id}-end`}
                                        type="text"
                                        value={endInput}
                                        placeholder="YYYY-MM-DD"
                                        onChange={(event) =>
                                            handleEndInputChange(
                                                event.target.value,
                                            )
                                        }
                                        aria-invalid={Boolean(inputError)}
                                    />
                                </div>
                            </div>

                            {inputError && (
                                <p className="drp-error" role="alert">
                                    {inputError}
                                </p>
                            )}

                            <div className="drp-actions">
                                <button
                                    type="button"
                                    onClick={closeDialog}
                                >
                                    Cancel
                                </button>

                                <button
                                    type="button"
                                    onClick={handleApply}
                                >
                                    Apply
                                </button>
                            </div>
                        </div>
                    </div>,
                    document.body,
                )}
        </>
    );
}