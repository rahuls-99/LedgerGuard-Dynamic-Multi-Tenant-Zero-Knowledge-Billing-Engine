

import AlertBanner from './AlertBanner';
import { useBanners } from './useBanners';

export type BannerRegionProps = {
  max?: number;
};

export function BannerRegion({
  max = 3,
}: BannerRegionProps) {
  const { banners, dismiss } = useBanners();

  const safeMax = Math.max(1, Math.floor(max));
  const visibleBanners = banners.slice(0, safeMax);
  const hiddenCount = Math.max(
    0,
    banners.length - visibleBanners.length,
  );

  if (banners.length === 0) {
    return null;
  }

  return (
    <section
      className="banner-region"
      aria-label="Notifications and alerts"
      aria-live="off"
    >
      <div className="banner-region__items">
        {visibleBanners.map((banner) => (
          <AlertBanner
            key={banner.id}
            {...banner}
            announce={false}
            onDismiss={() => dismiss(banner.id)}
          />
        ))}
      </div>

      {hiddenCount > 0 && (
        <p className="banner-region__overflow">
          {hiddenCount} more alerts
        </p>
      )}
    </section>
  );
}

export default BannerRegion;
