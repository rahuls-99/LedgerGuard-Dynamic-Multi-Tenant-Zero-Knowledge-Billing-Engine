import { describe, expect, it } from 'vitest';
import { fireEvent, render, screen } from '@testing-library/react';
import { BannerProvider } from './BannerProvider';
import { useBanners } from './useBanners';

function BannerTestControls() {
  const { banners, show, dismiss, clear } = useBanners();

  return (
    <div>
      <button
        onClick={() =>
          show({
            id: 'banner-one',
            severity: 'error',
            title: 'First alert',
            scope: 'security',
          })
        }
      >
        Add first
      </button>

      <button
        onClick={() =>
          show({
            id: 'banner-two',
            severity: 'warning',
            title: 'Second alert',
            scope: 'dashboard',
          })
        }
      >
        Add second
      </button>

      <button onClick={() => dismiss('banner-one')}>
        Dismiss first
      </button>

      <button onClick={() => clear('security')}>
        Clear security
      </button>

      <button onClick={() => clear()}>
        Clear all
      </button>

      <output data-testid="banner-list">
        {banners.map((banner) => banner.title).join(',')}
      </output>
    </div>
  );
}

function renderProvider() {
  return render(
    <BannerProvider>
      <BannerTestControls />
    </BannerProvider>,
  );
}

describe('BannerProvider', () => {
  it('provides banner context to its children', () => {
    renderProvider();

    expect(screen.getByTestId('banner-list').textContent).toBe('');
  });

  it('adds banners through the context', () => {
    renderProvider();

    fireEvent.click(screen.getByRole('button', { name: 'Add first' }));

    expect(screen.getByTestId('banner-list').textContent).toBe('First alert');
  });

  it('dismisses a banner by ID', () => {
    renderProvider();

    fireEvent.click(screen.getByRole('button', { name: 'Add first' }));
    fireEvent.click(screen.getByRole('button', { name: 'Dismiss first' }));

    expect(screen.getByTestId('banner-list').textContent).toBe('');
  });

  it('clears only banners in the requested scope', () => {
    renderProvider();

    fireEvent.click(screen.getByRole('button', { name: 'Add first' }));
    fireEvent.click(screen.getByRole('button', { name: 'Add second' }));
    fireEvent.click(screen.getByRole('button', { name: 'Clear security' }));

    expect(screen.getByTestId('banner-list').textContent).toBe('Second alert');
  });

  it('clears all banners when no scope is provided', () => {
    renderProvider();

    fireEvent.click(screen.getByRole('button', { name: 'Add first' }));
    fireEvent.click(screen.getByRole('button', { name: 'Add second' }));
    fireEvent.click(screen.getByRole('button', { name: 'Clear all' }));

    expect(screen.getByTestId('banner-list').textContent).toBe('');
  });

  it('creates polite and assertive live regions', () => {
    const { container } = renderProvider();

    expect(container.querySelector('[aria-live="polite"]')).toBeTruthy();
    expect(container.querySelector('[aria-live="assertive"]')).toBeTruthy();
  });
});