import React from 'react';
import './NewItemsBanner.css';

export interface NewItemsBannerProps {
    count: number;
    noun?: string;
    onRefresh: () => void;
    onDismiss: () => void;
    busy?: boolean;
}

export const NewItemsBanner: React.FC<NewItemsBannerProps> = ({
    count,
    noun = 'item',
    onRefresh,
    onDismiss,
    busy = false,
}) => {
    if (count <= 0) {
        return null;
    }

    const message = `${count} new ${noun}${count === 1 ? '' : 's'} available`;

    return (
        <div
            className="new-items-banner"
            role="status"
            aria-live="polite"
            aria-atomic="true"
            aria-busy={busy}
        >
            <span className="new-items-banner__message">
                {message}
            </span>

            <div className="new-items-banner__actions">
                <button
                    type="button"
                    className="new-items-banner__refresh"
                    onClick={onRefresh}
                    disabled={busy}
                >
                    {busy ? 'Refreshing…' : 'Refresh'}
                </button>

                <button
                    type="button"
                    className="new-items-banner__dismiss"
                    onClick={onDismiss}
                    aria-label="Dismiss new items notification"
                    disabled={busy}
                >
                    Dismiss
                </button>
            </div>
        </div>
    );
};

export default NewItemsBanner;
