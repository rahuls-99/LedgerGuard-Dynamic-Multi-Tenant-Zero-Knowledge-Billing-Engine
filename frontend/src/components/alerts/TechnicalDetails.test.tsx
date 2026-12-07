import { afterEach, describe, expect, it, vi } from 'vitest';
import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { TechnicalDetails } from './TechnicalDetails';

describe('TechnicalDetails', () => {
  afterEach(() => {
    vi.restoreAllMocks();
    Reflect.deleteProperty(document, 'execCommand');
  });

  it('shows only the technical details that are provided', () => {
    render(
      <TechnicalDetails
        details={{
          code: 'SIGNATURE_MISMATCH',
          traceId: 'trace-123',
          httpStatus: 401,
          serverTimeLabel: '2026-12-06 16:00 UTC',
        }}
      />,
    );

    expect(screen.getByText('SIGNATURE_MISMATCH')).toBeTruthy();
    expect(screen.getByText('trace-123')).toBeTruthy();
    expect(screen.getByText('401')).toBeTruthy();
    expect(screen.getByText('2026-12-06 16:00 UTC')).toBeTruthy();
  });

  it('copies a technical value using the clipboard API', async () => {
    const writeText = vi.fn().mockResolvedValue(undefined);

    Object.defineProperty(navigator, 'clipboard', {
      configurable: true,
      value: { writeText },
    });

    render(<TechnicalDetails details={{ code: 'KEY_REVOKED' }} />);

    fireEvent.click(screen.getByRole('button', { name: 'Copy Code' }));

    await waitFor(() => {
      expect(writeText).toHaveBeenCalledWith('KEY_REVOKED');
      expect(screen.getByText('Copied')).toBeTruthy();
    });
  });

  it('shows a helpful message when clipboard copying fails', async () => {
    const writeText = vi.fn().mockRejectedValue(new Error('Clipboard unavailable'));

    Object.defineProperty(navigator, 'clipboard', {
      configurable: true,
      value: { writeText },
    });

    render(<TechnicalDetails details={{ traceId: 'trace-456' }} />);

    fireEvent.click(screen.getByRole('button', { name: 'Copy Trace ID' }));

    await waitFor(() => {
      expect(
        screen.getByText('Unable to copy. Please select the value manually.'),
      ).toBeTruthy();
    });
  });

  it('supports the fallback copy method when clipboard API is unavailable', async () => {
    Object.defineProperty(navigator, 'clipboard', {
      configurable: true,
      value: undefined,
    });

    const execCommand = vi.fn().mockReturnValue(true);

    Object.defineProperty(document, 'execCommand', {
      configurable: true,
      value: execCommand,
    });

    render(<TechnicalDetails details={{ code: 'NONCE_REPLAY' }} />);

    fireEvent.click(screen.getByRole('button', { name: 'Copy Code' }));

    await waitFor(() => {
      expect(execCommand).toHaveBeenCalledWith('copy');
      expect(screen.getByText('Copied')).toBeTruthy();
    });
  });
});