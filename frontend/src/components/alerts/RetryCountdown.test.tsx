import { afterEach, describe, expect, it, vi } from 'vitest';
import { act, render, screen } from '@testing-library/react';
import { RetryCountdown } from './RetryCountdown';

describe('RetryCountdown', () => {
  afterEach(() => {
    vi.useRealTimers();
  });

  it('shows the initial waiting time', () => {
    render(<RetryCountdown seconds={30} />);

    expect(screen.getByText('30 seconds', { exact: true })).toBeTruthy();
  });

  it('becomes available when the countdown ends', () => {
    vi.useFakeTimers();
    const onElapsed = vi.fn();

    render(
      <RetryCountdown seconds={2} onElapsed={onElapsed} />,
    );

    act(() => {
      vi.advanceTimersByTime(2000);
    });

    expect(screen.getByText('Available now')).toBeTruthy();
    expect(onElapsed).toHaveBeenCalledTimes(1);
  });

  it('allows immediate retry for zero seconds', () => {
    const onElapsed = vi.fn();

    render(
      <RetryCountdown seconds={0} onElapsed={onElapsed} />,
    );

    expect(screen.getByText('Available now')).toBeTruthy();
    expect(onElapsed).toHaveBeenCalledTimes(1);
  });

  it('handles invalid negative durations as immediately available', () => {
    const onElapsed = vi.fn();

    render(
      <RetryCountdown seconds={-5} onElapsed={onElapsed} />,
    );

    expect(screen.getByText('Available now')).toBeTruthy();
    expect(onElapsed).toHaveBeenCalledTimes(1);
  });

  it('shows the long-wait message for durations over one hour', () => {
    render(<RetryCountdown seconds={3601} />);

    expect(screen.getByText('More than 1 hour')).toBeTruthy();
  });
});