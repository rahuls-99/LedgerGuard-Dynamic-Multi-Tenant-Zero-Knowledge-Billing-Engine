
import { inclusiveDaysBetween } from '../../utils/utcDate';
import { DATE_RANGE_PRESETS } from './presets';
import type { DateRangeValue, PresetId } from './types';

type PresetListProps = {
    maxDate: string;
    maxRangeDays: number;
    enabledPresets: PresetId[];
    selectedPreset: PresetId | null;
    onSelect: (range: DateRangeValue, id: PresetId) => void;
};

export function PresetList({
    maxDate,
    maxRangeDays,
    enabledPresets,
    selectedPreset,
    onSelect,
}: PresetListProps) {
    return (
        <div className="drp-preset-list" aria-label="Date range presets">
            {DATE_RANGE_PRESETS
                .filter((preset) => enabledPresets.includes(preset.id))
                .map((preset) => {
                    const range = preset.getRange(maxDate);
                    const rangeLength = range
                        ? inclusiveDaysBetween(range.from, range.to)
                        : null;

                    const disabled =
                        !range ||
                        rangeLength === null ||
                        rangeLength > maxRangeDays;

                    return (
                        <button
                            key={preset.id}
                            type="button"
                            className={`drp-preset ${
                                selectedPreset === preset.id
                                    ? 'drp-preset-active'
                                    : ''
                            }`}
                            disabled={disabled}
                            aria-pressed={selectedPreset === preset.id}
                            onClick={() => {
                                if (range && !disabled) {
                                    onSelect(range, preset.id);
                                }
                            }}
                        >
                            {preset.label}
                        </button>
                    );
                })}
        </div>
    );
}
