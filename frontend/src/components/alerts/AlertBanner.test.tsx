import { describe, expect, it, vi } from 'vitest';
import { fireEvent, render, screen } from '@testing-library/react';
import { AlertBanner } from './AlertBanner';

describe('AlertBanner', () => {
  it('renders an informational alert with status role', () => {
    render(
      <AlertBanner severity="info" title="Information">
        This is an information message.
      </AlertBanner>,
    );

    expect(
      screen.getByRole('status', { name: 'Information' }),
    ).toBeTruthy();

    expect(screen.getByText('Information', { selector: '.alert-banner__severity' })).toBeTruthy();
    expect(screen.getByText('This is an information message.')).toBeTruthy();
  });

  it('uses alert role for critical errors', () => {
    render(
      <AlertBanner severity="critical" title="Critical problem">
        Action is required.
      </AlertBanner>,
    );

    expect(
      screen.getByRole('alert', { name: 'Critical problem' }),
    ).toBeTruthy();
  });

  it('renders steps and technical details', () => {
    render(
      <AlertBanner
        severity="error"
        title="Request failed"
        steps={['Check your connection']}
        details={{ code: 'SIGNATURE_MISMATCH' }}
      >
        The request was rejected.
      </AlertBanner>,
    );

    expect(screen.getByText('What you can do')).toBeTruthy();
    expect(screen.getByText('Check your connection')).toBeTruthy();
    expect(screen.getByText('Technical details')).toBeTruthy();
    expect(screen.getByText('SIGNATURE_MISMATCH')).toBeTruthy();
  });

  it('calls onDismiss when dismissed', () => {
    const onDismiss = vi.fn();

    render(
      <AlertBanner
        severity="warning"
        title="Warning"
        dismissible
        onDismiss={onDismiss}
      />,
    );

    fireEvent.click(
      screen.getByRole('button', { name: 'Dismiss warning alert' }),
    );

    expect(onDismiss).toHaveBeenCalledTimes(1);
  });

  it('does not allow dismissal when persistent', () => {
    render(
      <AlertBanner
        severity="error"
        title="Persistent error"
        dismissible
        persistent
      />,
    );

    expect(
      screen.queryByRole('button', { name: 'Dismiss error alert' }),
    ).toBeNull();
  });

  it('renders message content as text rather than HTML', () => {
    const unsafeText = '<img src=x onerror=alert(1)>';

    render(
      <AlertBanner severity="info" title="Safe text">
        {unsafeText}
      </AlertBanner>,
    );

    expect(screen.getByText(unsafeText)).toBeTruthy();
    expect(document.querySelector('.alert-banner__message img')).toBeNull();
  });

  it('does not assign a live role when announce is false', () => {
    const { container } = render(
      <AlertBanner
        severity="info"
        title="Quiet notification"
        announce={false}
      />,
    );

    expect(
      container.querySelector('.alert-banner')?.getAttribute('role'),
    ).toBeNull();
  });
});