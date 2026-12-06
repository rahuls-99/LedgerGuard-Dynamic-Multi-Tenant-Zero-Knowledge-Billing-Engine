export type LimitStatus = 'OK' | 'WARNING' | 'EXCEEDED';

export interface LimitMeterSummaryProps {
    label: string;
    usedLabel: string;
    limitLabel: string;
    remainingLabel?: string;
    percentLabel: string;
    percentValue: string;
    status: LimitStatus;
    blocking?: boolean;
    enforced?: boolean;
    periodLabel: string;
}

export function validatePercentValue(value: unknown): value is string {
    return (
        typeof value === 'string' &&
        /^\d{1,5}(\.\d{1,2})?$/.test(value)
    );
}

export function buildSummary(props: LimitMeterSummaryProps): string {
    const parts = [
        props.label,
        `Used: ${props.usedLabel}`,
        `Limit: ${props.limitLabel}`,
        props.remainingLabel
            ? `Remaining: ${props.remainingLabel}`
            : undefined,
        props.percentLabel,
        `Status: ${props.status}`,
        props.blocking ? 'Charges blocked' : undefined,
        props.enforced ? 'Limit enforced' : 'Informational limit',
        props.periodLabel,
    ];

    return parts.filter((part): part is string => Boolean(part)).join('. ');
}
