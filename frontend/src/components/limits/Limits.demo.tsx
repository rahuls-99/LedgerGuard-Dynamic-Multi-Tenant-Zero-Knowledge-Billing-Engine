import React from 'react';
import {
    LimitMeter,
    LimitStatusChip,
    LimitCapRow,
    LimitNotice,
} from './index';

export const LimitsDemo: React.FC = () => {
    return (
        <main className="limits-demo">
            <h2>Billing Limits Demo</h2>

            <h3>Limit meter states</h3>

            <LimitMeter
                label="Monthly billing — OK"
                usedLabel="?4,000"
                limitLabel="?10,000"
                remainingLabel="?6,000"
                percentLabel="40%"
                percentValue="40"
                status="OK"
                enforced
                periodLabel="This month"
            />

            <LimitMeter
                label="Monthly billing — Warning"
                usedLabel="?8,000"
                limitLabel="?10,000"
                remainingLabel="?2,000"
                percentLabel="80%"
                percentValue="80"
                status="WARNING"
                enforced
                periodLabel="This month"
            />

            <LimitMeter
                label="Monthly billing — Exceeded"
                usedLabel="?11,111"
                limitLabel="?10,000"
                percentLabel="111.11%"
                percentValue="111.11"
                status="EXCEEDED"
                enforced
                periodLabel="This month"
            />

            <LimitMeter
                label="Blocked charges"
                usedLabel="?10,000"
                limitLabel="?10,000"
                percentLabel="100%"
                percentValue="100"
                status="EXCEEDED"
                blocking
                enforced
                periodLabel="This month"
            />

            <LimitMeter
                label="Informational limit"
                usedLabel="?500"
                limitLabel="?2,000"
                percentLabel="25%"
                percentValue="25"
                status="OK"
                enforced={false}
                periodLabel="This week"
                variant="compact"
            />

            <LimitMeter
                label="Invalid percentage example"
                usedLabel="Unavailable"
                limitLabel="?10,000"
                percentLabel="Unavailable"
                percentValue="12.345"
                status="WARNING"
                periodLabel="This month"
            />

            <LimitMeter
                label="Loading example"
                usedLabel=""
                limitLabel=""
                percentLabel=""
                percentValue="0"
                status="OK"
                periodLabel=""
                loading
            />

            <LimitMeter
                label="Refreshing example"
                usedLabel="?7,500"
                limitLabel="?10,000"
                percentLabel="75%"
                percentValue="75"
                status="OK"
                enforced
                periodLabel="This month"
                refreshing
            />

            <h3>Status chips</h3>
            <div>
                <LimitStatusChip status="OK" />
                <LimitStatusChip status="WARNING" />
                <LimitStatusChip status="EXCEEDED" />
                <LimitStatusChip status="WARNING" blocking />
            </div>

            <h3>Limit cap row</h3>
            <LimitCapRow
                label="Monthly transaction cap"
                value="?50,000"
                description="Maximum allowed transaction amount this month"
                enforced
            />

            <LimitCapRow
                label="Suggested monthly cap"
                value="?75,000"
                description="Informational guidance only"
                enforced={false}
            />

            <h3>Limit notices</h3>
            <LimitNotice
                variant="info"
                title="Billing information"
                message="Your current usage is within the configured limit."
            />

            <LimitNotice
                variant="warning"
                title="Approaching limit"
                message="Your monthly usage has reached the warning threshold."
            />

            <LimitNotice
                variant="blocked"
                title="Charges blocked"
                message="The configured billing limit has been reached."
                actionLabel="Review limits"
                onAction={() => alert('Review your billing limits')}
            />

            <LimitNotice
                variant="declined"
                title="Charge declined"
                message="This charge could not proceed because the billing limit was exceeded."
            />
        </main>
    );
};

export default LimitsDemo;
