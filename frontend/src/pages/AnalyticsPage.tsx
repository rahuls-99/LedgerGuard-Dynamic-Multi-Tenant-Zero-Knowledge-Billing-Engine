

import { useState } from 'react';
import { DateRangePicker } from '../components/DateRangePicker';
import type { DateRangeValue } from '../components/DateRangePicker';
import { addDays } from '../utils/utcDate';

export default function AnalyticsPage() {
    const [maxDate] = useState(
        () => new Date().toISOString().slice(0, 10),
    );

    const [dateRange, setDateRange] = useState<DateRangeValue>(() => ({
        from: addDays(maxDate, -6) ?? maxDate,
        to: maxDate,
    }));

    return (
        <div className="dashboard-container">
            <header className="dashboard-header">
                <h1>LedgerGuard</h1>
            </header>

            <main className="dashboard-content">
                <h2>Analytics</h2>

                <p>
                    View your organization analytics here.
                </p>

                <section aria-labelledby="analytics-date-heading">
                    <h3 id="analytics-date-heading">
                        Select date range
                    </h3>

                    <DateRangePicker
                        value={dateRange}
                        onChange={setDateRange}
                        maxDate={maxDate}
                    />

                    <p aria-live="polite">
                        Selected period: {dateRange.from} to {dateRange.to}
                    </p>
                </section>
            </main>
        </div>
    );
}
