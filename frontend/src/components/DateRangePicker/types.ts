export type DateRangeValue = {
    from: string;
    to: string;
};

export type PresetId =
    | 'last7Days'
    | 'last30Days'
    | 'thisMonth'
    | 'lastMonth';

export type DateRangePickerProps = {
    value: DateRangeValue;
    onChange: (value: DateRangeValue) => void;
    maxDate: string;
    minDate?: string;
    maxRangeDays?: number;
    presets?: PresetId[];
    disabled?: boolean;
    label?: string;
    error?: string;
};