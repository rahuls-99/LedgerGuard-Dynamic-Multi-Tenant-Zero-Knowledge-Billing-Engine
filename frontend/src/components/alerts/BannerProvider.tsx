
import React, {
  useCallback,
  useEffect,
  useMemo,
  useRef,
  useState,
} from 'react';

import {
  createBannerId,
  upsertBanner,
  removeBanner,
  clearBanners,
  type BannerSpec,
  type StoredBanner,
} from './bannerModel';

import {
  BannerContext,
  type BannerContextValue,
} from './useBanners';

type BannerProviderProps = {
  children: React.ReactNode;
};

type PendingAnnouncements = {
  critical: number;
  error: number;
  warning: number;
  info: number;
  success: number;
};

const createEmptyCounts = (): PendingAnnouncements => ({
  critical: 0,
  error: 0,
  warning: 0,
  info: 0,
  success: 0,
});

function buildAnnouncement(
  counts: PendingAnnouncements,
  urgent: boolean,
): string {
  const entries = Object.entries(counts).filter(
    ([severity, count]) =>
      count > 0 &&
      (urgent
        ? severity === 'critical' || severity === 'error'
        : severity !== 'critical' && severity !== 'error'),
  );

  const total = entries.reduce(
    (sum, [, count]) => sum + count,
    0,
  );

  if (total === 0) return '';

  const descriptions = entries.map(
    ([severity, count]) =>
      `${count} ${severity === 'critical' ? 'critical error' : severity}${count === 1 ? '' : 's'}`,
  );

  return `${total} new ${total === 1 ? 'alert' : 'alerts'}: ${descriptions.join(', ')}.`;
}

export function BannerProvider({
  children,
}: BannerProviderProps) {
  const [banners, setBanners] = useState<StoredBanner[]>([]);
  const [politeAnnouncement, setPoliteAnnouncement] = useState('');
  const [assertiveAnnouncement, setAssertiveAnnouncement] =
    useState('');

  const bannersRef = useRef<StoredBanner[]>([]);
  const pendingRef = useRef<PendingAnnouncements>(
    createEmptyCounts(),
  );
  const announcementTimer = useRef<number | undefined>(undefined);

  useEffect(() => {
    return () => {
      if (announcementTimer.current !== undefined) {
        window.clearTimeout(announcementTimer.current);
        announcementTimer.current = undefined;
      }
    };
  }, []);

  const show = useCallback((spec: BannerSpec): string => {
    const id = spec.id ?? createBannerId();

    const existing = bannersRef.current.find(
      (banner) => banner.id === id,
    );

    const isNewContent =
      !existing ||
      existing.title !== spec.title ||
      existing.severity !== spec.severity ||
      existing.children !== spec.children;

    const banner: StoredBanner = {
      ...spec,
      id,
      createdAt: existing?.createdAt ?? Date.now(),
    };

    const updated = upsertBanner(
      bannersRef.current,
      banner,
    );

    bannersRef.current = updated;
    setBanners(updated);

    if (isNewContent && spec.announce !== false) {
      pendingRef.current[spec.severity] += 1;

      if (announcementTimer.current !== undefined) {
        window.clearTimeout(announcementTimer.current);
      }

      announcementTimer.current = window.setTimeout(() => {
        const counts = pendingRef.current;

        setAssertiveAnnouncement(
          buildAnnouncement(counts, true),
        );

        setPoliteAnnouncement(
          buildAnnouncement(counts, false),
        );

        pendingRef.current = createEmptyCounts();
        announcementTimer.current = undefined;
      }, 250);
    }

    return id;
  }, []);

  const dismiss = useCallback((id: string) => {
    const updated = removeBanner(bannersRef.current, id);
    bannersRef.current = updated;
    setBanners(updated);
  }, []);

  const clear = useCallback((scope?: string) => {
    const updated = clearBanners(bannersRef.current, scope);
    bannersRef.current = updated;
    setBanners(updated);
  }, []);

  const value = useMemo<BannerContextValue>(
    () => ({
      banners,
      show,
      dismiss,
      clear,
    }),
    [banners, show, dismiss, clear],
  );

  return (
    <BannerContext.Provider value={value}>
      <div
        className="banner-provider__live-region"
        role="status"
        aria-live="polite"
        aria-atomic="true"
      >
        {politeAnnouncement}
      </div>

      <div
        className="banner-provider__live-region"
        role="alert"
        aria-live="assertive"
        aria-atomic="true"
      >
        {assertiveAnnouncement}
      </div>

      {children}
    </BannerContext.Provider>
  );
}

export default BannerProvider;
