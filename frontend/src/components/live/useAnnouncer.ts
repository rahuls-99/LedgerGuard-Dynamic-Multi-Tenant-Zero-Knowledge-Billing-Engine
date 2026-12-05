import { useCallback, useEffect, useRef, useState } from 'react';

export type AnnouncerPriority = 'polite' | 'assertive';

export interface AnnouncerOptions {
    priority?: AnnouncerPriority;
    delay?: number;
}

export const useAnnouncer = () => {
    const [message, setMessage] = useState('');
    const [priority, setPriority] = useState<AnnouncerPriority>('polite');
    const timerRef = useRef<ReturnType<typeof setTimeout> | null>(null);

    const announce = useCallback(
        (
            nextMessage: string,
            options: AnnouncerOptions = {},
        ) => {
            if (timerRef.current) {
                clearTimeout(timerRef.current);
            }

            const { priority: nextPriority = 'polite', delay = 0 } = options;

            setMessage('');
            setPriority(nextPriority);

            timerRef.current = setTimeout(() => {
                setMessage(nextMessage);
                timerRef.current = null;
            }, Math.max(0, delay));
        },
        [],
    );

    const clearAnnouncement = useCallback(() => {
        if (timerRef.current) {
            clearTimeout(timerRef.current);
            timerRef.current = null;
        }

        setMessage('');
    }, []);

    useEffect(() => {
        return () => {
            if (timerRef.current) {
                clearTimeout(timerRef.current);
            }
        };
    }, []);

    return {
        message,
        priority,
        announce,
        clearAnnouncement,
    };
};

export default useAnnouncer;
