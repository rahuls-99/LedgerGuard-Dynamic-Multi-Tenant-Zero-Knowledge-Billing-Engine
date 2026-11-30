export type TrendDirection = 'up' | 'down' | 'flat' | 'unavailable';

export interface TrendResult {
    direction: TrendDirection;
    displayValue: string;
}

export function getTrend(
    changePercent: string | null | undefined
): TrendResult {
    if (changePercent === null || changePercent === undefined) {
        return {
            direction: 'unavailable',
            displayValue: 'No previous data',
        };
    }

    const value = changePercent.trim();

    if (value === '') {
        return {
            direction: 'unavailable',
            displayValue: 'No previous data',
        };
    }

    if (!/^[+-]?\d+(\.\d+)?$/.test(value)) {
        return {
            direction: 'unavailable',
            displayValue: 'No previous data',
        };
    }

    if (/^[+-]?0+(\.0+)?$/.test(value)) {
        return {
            direction: 'flat',
            displayValue: '0%',
        };
    }

    if (value.startsWith('-')) {
        return {
            direction: 'down',
            displayValue: `\u2212${value.slice(1)}%`,
        };
    }

    return {
        direction: 'up',
        displayValue: `+${value.replace(/^\+/, '')}%`,
    };
}