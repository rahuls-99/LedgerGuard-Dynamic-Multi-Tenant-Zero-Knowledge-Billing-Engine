export type LiveState =
    | 'live'
    | 'connecting'
    | 'reconnecting'
    | 'paused'
    | 'offline'
    | 'limited'
    | 'unauthorized'
    | 'failed'
    | 'disabled';

export type LiveTone = 'success' | 'neutral' | 'warning' | 'danger';

export interface LiveStateInfo {
    label: string;
    description: string;
    tone: LiveTone;
    icon: string;
}

export const LIVE_STATE_MODEL: Record<LiveState, LiveStateInfo> = {
    live: {
        label: 'Live',
        description: 'Live updates are active. Numbers update automatically.',
        tone: 'success',
        icon: 'check-circle',
    },
    connecting: {
        label: 'Connecting',
        description: 'Opening the live updates connection.',
        tone: 'neutral',
        icon: 'loader',
    },
    reconnecting: {
        label: 'Reconnecting',
        description: 'The connection was lost. Displayed data may be stale.',
        tone: 'warning',
        icon: 'refresh-cw',
    },
    paused: {
        label: 'Paused',
        description: 'Live updates are paused while this tab is hidden.',
        tone: 'neutral',
        icon: 'pause-circle',
    },
    offline: {
        label: 'Offline',
        description: 'You are offline. Updates will resume when the connection returns.',
        tone: 'neutral',
        icon: 'cloud-off',
    },
    limited: {
        label: 'Limited',
        description: 'Too many tabs are open. Live updates will retry shortly.',
        tone: 'warning',
        icon: 'alert-triangle',
    },
    unauthorized: {
        label: 'Signed out',
        description: 'Your session has expired. Sign in again to receive live updates.',
        tone: 'danger',
        icon: 'lock',
    },
    failed: {
        label: 'Unavailable',
        description: 'Live updates are unavailable. You can try again.',
        tone: 'danger',
        icon: 'x-circle',
    },
    disabled: {
        label: 'Off',
        description: 'Live updates are turned off.',
        tone: 'neutral',
        icon: 'minus-circle',
    },
};

export function getLiveStateInfo(state: LiveState): LiveStateInfo {
    return LIVE_STATE_MODEL[state];
}
