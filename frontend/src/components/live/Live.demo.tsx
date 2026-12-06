import React, { useState } from 'react';
import {
    LiveIndicator,
    NotificationBell,
    NewItemsBanner,
} from './index';
import type { LiveState, NotificationItem } from './index';

const liveStates: LiveState[] = [
    'live',
    'connecting',
    'reconnecting',
    'paused',
    'offline',
    'limited',
    'unauthorized',
    'failed',
    'disabled',
];

const demoNotifications: NotificationItem[] = [
    {
        id: 'demo-1',
        status: 'SUCCESS',
        typeLabel: 'Payment received',
        transactionId: 'TXN-2026-001',
        transactionIdShort: 'TXN-001',
        amountLabel: '₹1,500.00',
        timeIso: '2026-12-05T10:00:00.000Z',
        timeLabel: '10:00 AM',
        read: false,
    },
    {
        id: 'demo-2',
        status: 'FAILED',
        typeLabel: 'Payment failed',
        transactionId: 'TXN-2026-002',
        transactionIdShort: 'TXN-002',
        amountLabel: '₹2,000.00',
        timeIso: '2026-12-05T10:05:00.000Z',
        timeLabel: '10:05 AM',
        read: false,
    },
    {
        id: 'demo-3',
        status: 'ROLLED_BACK',
        typeLabel: 'Payment rolled back',
        transactionId: 'TXN-2026-003',
        transactionIdShort: 'TXN-003',
        amountLabel: '₹750.00',
        timeIso: '2026-12-05T10:10:00.000Z',
        timeLabel: '10:10 AM',
        read: true,
    },
];

export const LiveDemo: React.FC = () => {
    const [notifications, setNotifications] =
        useState<NotificationItem[]>(demoNotifications);
    const [bannerVisible, setBannerVisible] = useState(true);
    const [busy, setBusy] = useState(false);

    const unreadCount = notifications.filter(
        (item) => !item.read,
    ).length;

    const markAllRead = () => {
        setNotifications((current) =>
            current.map((item) => ({ ...item, read: true })),
        );
    };

    const markRead = (id: string) => {
        setNotifications((current) =>
            current.map((item) =>
                item.id === id ? { ...item, read: true } : item,
            ),
        );
    };

    const clearNotifications = () => {
        setNotifications([]);
    };

    const refreshItems = () => {
        setBusy(true);

        window.setTimeout(() => {
            setBusy(false);
            setBannerVisible(false);
        }, 1000);
    };

    return (
        <main className="live-demo">
            <h1>LedgerGuard — Day 19 Live Components Demo</h1>

            <section aria-labelledby="live-states-heading">
                <h2 id="live-states-heading">Live connection states</h2>

                <div className="live-demo__states">
                    {liveStates.map((state) => (
                        <div className="live-demo__state" key={state}>
                            <LiveIndicator
                                state={state}
                                variant="full"
                                lastEventLabel="Updated just now"
                                attempt={state === 'reconnecting' ? 2 : undefined}
                                onRetry={() => {
                                    console.info(`Retry requested for ${state}`);
                                }}
                            />
                        </div>
                    ))}
                </div>
            </section>

            <section aria-labelledby="notifications-heading">
                <h2 id="notifications-heading">Notifications</h2>

                <p>Notifications with success, failed, and rolled-back examples.</p>

                <NotificationBell
                    items={notifications}
                    unreadCount={unreadCount}
                    onMarkAllRead={markAllRead}
                    onMarkRead={markRead}
                    onClear={clearNotifications}
                    onItemSelect={(item) => {
                        console.info('Selected notification:', item.id);
                    }}
                />

                <h3>Empty notification example</h3>

                <NotificationBell
                    items={[]}
                    unreadCount={0}
                    onMarkAllRead={() => {}}
                    onMarkRead={() => {}}
                    onClear={() => {}}
                />
            </section>

            <section aria-labelledby="banner-heading">
                <h2 id="banner-heading">New items banners</h2>

                {bannerVisible && (
                    <NewItemsBanner
                        count={1}
                        noun="transaction"
                        busy={busy}
                        onRefresh={refreshItems}
                        onDismiss={() => setBannerVisible(false)}
                    />
                )}

                <NewItemsBanner
                    count={5}
                    noun="transaction"
                    onRefresh={() => console.info('Refresh requested')}
                    onDismiss={() => console.info('Banner dismissed')}
                />

                <NewItemsBanner
                    count={3}
                    noun="transaction"
                    busy
                    onRefresh={() => {}}
                    onDismiss={() => {}}
                />
            </section>
        </main>
    );
};

export default LiveDemo;
