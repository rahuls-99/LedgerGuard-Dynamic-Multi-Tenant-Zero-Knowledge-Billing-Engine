import { render, screen } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import { ChartCard } from './ChartCard';

describe('ChartCard', () => {
  it('renders the chart title and subtitle', () => {
    render(
      <ChartCard title="Revenue" subtitle="Monthly revenue overview">
        <div>Chart content</div>
      </ChartCard>
    );

    expect(screen.getByText('Revenue')).toBeInTheDocument();
    expect(
      screen.getByText('Monthly revenue overview')
    ).toBeInTheDocument();
  });

  it('renders children in ready state', () => {
    render(
      <ChartCard title="Revenue" state="ready">
        <div>My chart content</div>
      </ChartCard>
    );

    expect(screen.getByText('My chart content')).toBeInTheDocument();
  });

  it('renders the loading skeleton', () => {
    render(<ChartCard title="Revenue" state="loading" />);

    expect(
      screen.getByRole('status', { name: 'Loading Revenue' })
    ).toBeInTheDocument();

    expect(screen.getByRole('region', { name: 'Revenue' }))
      .toHaveAttribute('aria-busy', 'true');
  });

  it('renders the refreshing state', () => {
    render(<ChartCard title="Revenue" state="refreshing" />);

    expect(screen.getByText('Refreshing chart...')).toBeInTheDocument();
  });

  it('renders the empty state', () => {
    render(
      <ChartCard
        title="Revenue"
        state="empty"
        emptyReason="no-results"
      />
    );

    expect(screen.getByRole('status')).toBeInTheDocument();
  });

  it('renders the error state with a custom message', () => {
    render(
      <ChartCard
        title="Revenue"
        state="error"
        errorMessage="Revenue data failed to load."
      />
    );

    expect(screen.getByRole('alert')).toBeInTheDocument();
    expect(
      screen.getByText('Revenue data failed to load.')
    ).toBeInTheDocument();
  });

  it('calls onRetry when retry is clicked', () => {
    const onRetry = vi.fn();

    render(
      <ChartCard
        title="Revenue"
        state="error"
        onRetry={onRetry}
      />
    );

    screen.getByRole('button', { name: 'Try again' }).click();

    expect(onRetry).toHaveBeenCalledTimes(1);
  });
});
