import { render, screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import { ChartEmpty } from './ChartEmpty';

describe('ChartEmpty', () => {
  it('renders the no-usage message', () => {
    render(<ChartEmpty reason="no-usage" />);

    expect(screen.getByRole('status')).toBeInTheDocument();
    expect(screen.getByText(/no usage/i)).toBeInTheDocument();
  });

  it('renders the no-results message', () => {
    render(<ChartEmpty reason="no-results" />);

    expect(screen.getByRole('status')).toBeInTheDocument();
    expect(screen.getByText(/no results/i)).toBeInTheDocument();
  });

  it('renders the zero-values message', () => {
    render(<ChartEmpty reason="zero-values" />);

    expect(screen.getByRole('status')).toBeInTheDocument();
  });

  it('renders the not-available message', () => {
    render(<ChartEmpty reason="not-available" />);

    expect(screen.getByRole('status')).toBeInTheDocument();
  });

  it('supports a custom title and message', () => {
    render(
      <ChartEmpty
        reason="no-usage"
        title="Nothing to display"
        message="Your chart will appear when data is available."
      />
    );

    expect(screen.getByText('Nothing to display')).toBeInTheDocument();
    expect(
      screen.getByText('Your chart will appear when data is available.')
    ).toBeInTheDocument();
  });
});