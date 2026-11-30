import { fireEvent, render, screen } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import { ChartError } from './ChartError';

describe('ChartError', () => {
  it('renders the error title and message', () => {
    render(
      <ChartError
        title="Chart failed"
        message="Unable to load chart data."
      />
    );

    expect(screen.getByRole('alert')).toBeInTheDocument();
    expect(screen.getByText('Chart failed')).toBeInTheDocument();
    expect(
      screen.getByText('Unable to load chart data.')
    ).toBeInTheDocument();
  });

  it('renders the trace ID when provided', () => {
    render(
      <ChartError
        title="Chart failed"
        message="Unable to load chart data."
        traceId="TRACE-123"
      />
    );

    expect(screen.getByText('Trace ID: TRACE-123')).toBeInTheDocument();
  });

  it('renders the retry button and calls onRetry', () => {
    const onRetry = vi.fn();

    render(
      <ChartError
        title="Chart failed"
        message="Unable to load chart data."
        onRetry={onRetry}
      />
    );

    fireEvent.click(screen.getByRole('button', { name: 'Try again' }));

    expect(onRetry).toHaveBeenCalledTimes(1);
  });

  it('renders the selected error variant', () => {
    const { container } = render(
      <ChartError
        title="Network error"
        message="Please check your connection."
        variant="network"
      />
    );

    expect(
      container.querySelector('.error-state--network')
    ).toBeInTheDocument();
  });
});