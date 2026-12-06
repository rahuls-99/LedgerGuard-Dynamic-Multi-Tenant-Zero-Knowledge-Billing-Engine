import { describe, expect, it } from 'vitest';
import {
  clearBanners,
  removeBanner,
  sortBanners,
  upsertBanner,
  type StoredBanner,
} from './bannerModel';
import { getSeverityModel } from './severityModel';

function makeBanner(
  id: string,
  severity: StoredBanner['severity'],
  createdAt: number,
  scope?: string,
): StoredBanner {
  return {
    id,
    severity,
    title: `Banner ${id}`,
    createdAt,
    scope,
  };
}

describe('severityModel', () => {
  it('uses status role for informational severities', () => {
    expect(getSeverityModel('info').role).toBe('status');
    expect(getSeverityModel('success').role).toBe('status');
    expect(getSeverityModel('warning').role).toBe('status');
  });

  it('uses alert role for error severities', () => {
    expect(getSeverityModel('error').role).toBe('alert');
    expect(getSeverityModel('critical').role).toBe('alert');
  });
});

describe('bannerModel', () => {
  it('sorts banners by severity priority', () => {
    const result = sortBanners([
      makeBanner('success', 'success', 1),
      makeBanner('warning', 'warning', 2),
      makeBanner('critical', 'critical', 3),
      makeBanner('error', 'error', 4),
      makeBanner('info', 'info', 5),
    ]);

    expect(result.map((banner) => banner.id)).toEqual([
      'critical',
      'error',
      'warning',
      'info',
      'success',
    ]);
  });

  it('shows newer banners first within the same severity', () => {
    const result = sortBanners([
      makeBanner('old', 'warning', 10),
      makeBanner('new', 'warning', 20),
    ]);

    expect(result.map((banner) => banner.id)).toEqual([
      'new',
      'old',
    ]);
  });

  it('adds a new banner', () => {
    const result = upsertBanner(
      [],
      makeBanner('one', 'info', 10),
    );

    expect(result).toHaveLength(1);
    expect(result[0].id).toBe('one');
  });

  it('updates an existing banner without changing its creation time', () => {
    const original = makeBanner('one', 'info', 10);
    const updated = {
      ...makeBanner('one', 'error', 50),
      title: 'Updated title',
    };

    const result = upsertBanner([original], updated);

    expect(result).toHaveLength(1);
    expect(result[0].title).toBe('Updated title');
    expect(result[0].severity).toBe('error');
    expect(result[0].createdAt).toBe(10);
  });

  it('removes a banner by ID', () => {
    const result = removeBanner(
      [
        makeBanner('one', 'info', 10),
        makeBanner('two', 'error', 20),
      ],
      'one',
    );

    expect(result.map((banner) => banner.id)).toEqual(['two']);
  });

  it('clears only banners matching the requested scope', () => {
    const banners = [
      makeBanner('one', 'info', 10, 'dashboard'),
      makeBanner('two', 'error', 20, 'ledger'),
    ];

    const result = clearBanners(banners, 'dashboard');

    expect(result.map((banner) => banner.id)).toEqual(['two']);
  });

  it('clears every banner when no scope is provided', () => {
    const result = clearBanners([
      makeBanner('one', 'info', 10, 'dashboard'),
      makeBanner('two', 'error', 20, 'ledger'),
    ]);

    expect(result).toEqual([]);
  });
});