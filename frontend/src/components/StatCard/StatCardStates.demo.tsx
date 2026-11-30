
import React from 'react';
import { StatCard } from './StatCard';

export const StatCardStatesDemo: React.FC = () => {
    return (
        <div className="stat-card-demo">
            <h2>StatCard Variants</h2>

            <div className="stat-card-demo__grid">
                <StatCard
                    title="Total Revenue"
                    value="₹1,25,000"
                    changePercent="+12.5%"
                    goodDirection="up"
                    comparisonLabel="vs last month"
                />

                <StatCard
                    title="Failed Payments"
                    value="24"
                    changePercent="-8.2%"
                    goodDirection="down"
                    comparisonLabel="vs last month"
                />

                <StatCard
                    title="Active Customers"
                    value="1,240"
                    changePercent="0%"
                    comparisonLabel="vs last month"
                />

                <StatCard
                    title="Total Invoices"
                    value="850"
                    variant="compact"
                />
            </div>

            <h2>StatCard Loading States</h2>

            <div className="stat-card-demo__grid">
                <StatCard
                    title="Loading Example"
                    value="0"
                    loading
                />

                <StatCard
                    title="Refreshing Example"
                    value="₹1,25,000"
                    refreshing
                />
            </div>
        </div>
    );
};

export default StatCardStatesDemo;
