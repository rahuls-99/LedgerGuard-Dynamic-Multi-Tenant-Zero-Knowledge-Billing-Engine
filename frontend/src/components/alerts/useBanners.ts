
import {
  createContext,
  useContext,
} from 'react';
import type { BannerSpec, StoredBanner } from './bannerModel';

export type BannerContextValue = {
  banners: StoredBanner[];
  show: (spec: BannerSpec) => string;
  dismiss: (id: string) => void;
  clear: (scope?: string) => void;
};

export const BannerContext =
  createContext<BannerContextValue | undefined>(undefined);

export function useBanners(): BannerContextValue {
  const context = useContext(BannerContext);

  if (!context) {
    throw new Error(
      'useBanners must be used inside a BannerProvider.',
    );
  }

  return context;
}

export default useBanners;
