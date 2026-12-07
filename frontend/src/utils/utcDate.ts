
const DAY_MS = 24 * 60 * 60 * 1000;

const YMD_PATTERN = /^(\d{4})-(\d{2})-(\d{2})$/;

/**
 * Creates a UTC timestamp without JavaScript's special
 * 1900 offset for years 0000–0099.
 */
function createUtcTimestamp(
    year: number,
    month: number,
    day: number,
): number {
    const date = new Date(0);
    date.setUTCFullYear(year, month, day);
    date.setUTCHours(0, 0, 0, 0);

    return date.getTime();
}

/**
 * Parses a strict YYYY-MM-DD calendar date into a UTC timestamp.
 * Returns null for invalid dates. Never throws.
 */
export function parseYmd(value: string): number | null {
    const match = YMD_PATTERN.exec(value);

    if (!match) return null;

    const year = Number(match[1]);
    const month = Number(match[2]);
    const day = Number(match[3]);

    const timestamp = createUtcTimestamp(year, month - 1, day);
    const parsed = new Date(timestamp);

    if (
        parsed.getUTCFullYear() !== year ||
        parsed.getUTCMonth() !== month - 1 ||
        parsed.getUTCDate() !== day
    ) {
        return null;
    }

    return timestamp;
}

/**
 * Formats a UTC timestamp as YYYY-MM-DD.
 */
export function formatYmd(timestamp: number): string {
    const date = new Date(timestamp);

    if (!Number.isFinite(timestamp) || Number.isNaN(date.getTime())) {
        throw new RangeError('Invalid timestamp');
    }

    const year = String(date.getUTCFullYear()).padStart(4, '0');
    const month = String(date.getUTCMonth() + 1).padStart(2, '0');
    const day = String(date.getUTCDate()).padStart(2, '0');

    return `${year}-${month}-${day}`;
}

/**
 * Adds an integer number of calendar days to a YYYY-MM-DD date.
 */
export function addDays(value: string, amount: number): string | null {
    const timestamp = parseYmd(value);

    if (timestamp === null || !Number.isInteger(amount)) return null;

    return formatYmd(timestamp + amount * DAY_MS);
}

/**
 * Returns the signed number of calendar days from a to b.
 */
export function daysBetween(a: string, b: string): number | null {
    const start = parseYmd(a);
    const end = parseYmd(b);

    if (start === null || end === null) return null;

    return (end - start) / DAY_MS;
}

/**
 * Returns the inclusive number of calendar days in a range.
 */
export function inclusiveDaysBetween(
    a: string,
    b: string,
): number | null {
    const difference = daysBetween(a, b);

    if (difference === null) return null;

    return Math.abs(difference) + 1;
}

/**
 * Returns the first calendar day of the given month.
 */
export function startOfMonthUtc(value: string): string | null {
    const timestamp = parseYmd(value);

    if (timestamp === null) return null;

    const date = new Date(timestamp);

    return formatYmd(
        createUtcTimestamp(date.getUTCFullYear(), date.getUTCMonth(), 1),
    );
}

/**
 * Returns the last calendar day of the given month.
 */
export function endOfMonthUtc(value: string): string | null {
    const timestamp = parseYmd(value);

    if (timestamp === null) return null;

    const date = new Date(timestamp);

    return formatYmd(
        createUtcTimestamp(
            date.getUTCFullYear(),
            date.getUTCMonth() + 1,
            0,
        ),
    );
}

/**
 * Adds calendar months, clamping the day to the last valid day
 * in the destination month.
 */
export function addMonths(value: string, amount: number): string | null {
    const timestamp = parseYmd(value);

    if (timestamp === null || !Number.isInteger(amount)) return null;

    const date = new Date(timestamp);
    const year = date.getUTCFullYear();
    const month = date.getUTCMonth();
    const day = date.getUTCDate();

    const targetMonth = createUtcTimestamp(year, month + amount, 1);
    const targetDate = new Date(targetMonth);
    const targetYear = targetDate.getUTCFullYear();
    const targetMonthIndex = targetDate.getUTCMonth();

    const lastDay = new Date(
        createUtcTimestamp(targetYear, targetMonthIndex + 1, 0),
    ).getUTCDate();

    return formatYmd(
        createUtcTimestamp(
            targetYear,
            targetMonthIndex,
            Math.min(day, lastDay),
        ),
    );
}

/**
 * Returns the weekday with Monday = 0 and Sunday = 6.
 */
export function weekdayMon0(value: string): number | null {
    const timestamp = parseYmd(value);

    if (timestamp === null) return null;

    return (new Date(timestamp).getUTCDay() + 6) % 7;
}

/**
 * Compares two valid YYYY-MM-DD dates.
 */
export function compareYmd(
    a: string,
    b: string,
): -1 | 0 | 1 | null {
    if (parseYmd(a) === null || parseYmd(b) === null) return null;

    if (a < b) return -1;
    if (a > b) return 1;

    return 0;
}

/**
 * Checks whether a year is a Gregorian leap year.
 */
export function isLeapYear(year: number): boolean {
    if (!Number.isInteger(year)) return false;

    return year % 4 === 0 && (year % 100 !== 0 || year % 400 === 0);
}

/**
 * Formats a YYYY-MM-DD date for display using UTC.
 */
export function formatYmdDisplay(value: string): string | null {
    const timestamp = parseYmd(value);

    if (timestamp === null) return null;

    return new Intl.DateTimeFormat('en-GB', {
        timeZone: 'UTC',
        day: 'numeric',
        month: 'short',
        year: 'numeric',
    }).format(new Date(timestamp));
}
