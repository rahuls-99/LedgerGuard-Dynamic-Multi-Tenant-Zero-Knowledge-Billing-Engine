import { render, screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import { ChartSkeleton } from './ChartSkeleton';

describe('ChartSkeleton', () => {
  it('renders the line chart skeleton', () => {
    render(<ChartSkeleton variant="line" title="Revenue" />);

    expect(
      screen.getByRole('status', { name: 'Loading Revenue' })
    ).toBeInTheDocument();
  });

  it('renders the bar chart skeleton', () => {
    render(<ChartSkeleton variant="bar" title="Transactions" />);

    expect(
      screen.getByRole('status', { name: 'Loading Transactions' })
    ).toBeInTheDocument();
  });

  it('renders the doughnut chart skeleton', () => {
    render(<ChartSkeleton variant="doughnut" title="Expenses" />);

    expect(
      screen.getByRole('status', { name: 'Loading Expenses' })
    ).toBeInTheDocument();
  });
});