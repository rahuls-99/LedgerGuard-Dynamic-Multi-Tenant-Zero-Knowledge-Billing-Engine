
import type { AlertBannerProps } from './AlertBanner';

export type BannerSpec = Omit<AlertBannerProps, 'onDismiss'> & {
  scope?: string;
};

export type StoredBanner = BannerSpec & {
  id: string;
  createdAt: number;
};

const SEVERITY_PRIORITY: Record<
  BannerSpec['severity'],
  number
> = {
  critical: 0,
  error: 1,
  warning: 2,
  info: 3,
  success: 4,
};

export function sortBanners(
  banners: StoredBanner[],
): StoredBanner[] {
  return [...banners].sort((a, b) => {
    const priorityDifference =
      SEVERITY_PRIORITY[a.severity] -
      SEVERITY_PRIORITY[b.severity];

    if (priorityDifference !== 0) {
      return priorityDifference;
    }

    return b.createdAt - a.createdAt;
  });
}

export function createBannerId(): string {
  return `banner-${Date.now()}-${Math.random()
    .toString(36)
    .slice(2, 9)}`;
}

export function upsertBanner(
  banners: StoredBanner[],
  banner: StoredBanner,
): StoredBanner[] {
  const existingIndex = banners.findIndex(
    (item) => item.id === banner.id,
  );

  if (existingIndex === -1) {
    return sortBanners([...banners, banner]);
  }

  const updated = [...banners];
  updated[existingIndex] = {
    ...updated[existingIndex],
    ...banner,
    createdAt: updated[existingIndex].createdAt,
  };

  return sortBanners(updated);
}

export function removeBanner(
  banners: StoredBanner[],
  id: string,
): StoredBanner[] {
  return banners.filter((banner) => banner.id !== id);
}

export function clearBanners(
  banners: StoredBanner[],
  scope?: string,
): StoredBanner[] {
  if (scope === undefined) {
    return [];
  }

  return banners.filter((banner) => banner.scope !== scope);
}
