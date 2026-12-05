
import React, { useEffect, useState } from 'react';
import {
    getLiveStateInfo,
    type LiveState,
} from './liveStateModel';
import './LiveIndicator.css';

export interface LiveIndicatorProps {
    state: LiveState;
    variant?: 'compact' | 'full';
    lastEventLabel?: string;
    attempt?: number;
    onRetry?: () => void;
}

export const LiveIndicator: React.FC<LiveIndicatorProps> = ({
    state,
    variant = 'full',
    lastEventLabel,
    attempt,
    onRetry,
}) => {
    const [detailsOpen, setDetailsOpen] = useState(false);
    const info = getLiveStateInfo(state);

    useEffect(() => {
        if (!detailsOpen) {
            return;
        }

        const handleKeyDown = (event: KeyboardEvent) => {
            if (event.key === 'Escape') {
                setDetailsOpen(false);
            }
        };

        document.addEventListener('keydown', handleKeyDown);

        return () => {
            document.removeEventListener('keydown', handleKeyDown);
        };
    }, [detailsOpen]);

    const canRetry =
        (state === 'failed' ||
            state === 'limited' ||
            state === 'paused') &&
        Boolean(onRetry);

    const label =
        state === 'reconnecting' && attempt !== undefined
            ? `${info.label} (attempt ${attempt})`
            : info.label;

    return (
        <div
            className={`live-indicator live-indicator--${variant} live-indicator--${info.tone}`}
        >
            <button
                type="button"
                className="live-indicator__details-trigger"
                aria-expanded={detailsOpen}
                aria-label={`${label}. ${info.description}`}
                onClick={() => setDetailsOpen((open) => !open)}
            >
                <span
                    className={`live-indicator__icon live-indicator__icon--${state}`}
                    aria-hidden="true"
                >
                    {state === 'live' ? '● ✓' :
                        state === 'connecting' ? '◌' :
                            state === 'reconnecting' ? '↻' :
                                state === 'paused' ? 'Ⅱ' :
                                    state === 'offline' ? '☁̸' :
                                        state === 'limited' ? '⚠' :
                                            state === 'unauthorized' ? '🔒' :
                                                state === 'failed' ? '✕' : '—'}
                </span>

                <span className="live-indicator__label">
                    {label}
                </span>
            </button>

            {variant === 'full' && (
                <span className="live-indicator__description">
                    {info.description}
                </span>
            )}

            {lastEventLabel && (
                <span className="live-indicator__last-event">
                    Last update: {lastEventLabel}
                </span>
            )}

            {detailsOpen && (
                <div
                    className="live-indicator__details"
                    role="status"
                >
                    <p>{info.description}</p>
                    {lastEventLabel && (
                        <p>Last update: {lastEventLabel}</p>
                    )}
                </div>
            )}

            {canRetry && (
                <button
                    type="button"
                    className="live-indicator__retry"
                    onClick={onRetry}
                >
                    Try again
                </button>
            )}
        </div>
    );
};

export default LiveIndicator;
