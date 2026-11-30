
import { describe, it, expect } from 'vitest';
import { render, screen } from '@testing-library/react';
import { TrendIndicator } from './TrendIndicator';

describe('TrendIndicator', () => {
    it('shows a positive trend', () => {
        render(<TrendIndicator changePercent="12.5" />);

        expect(screen.getByText('+12.5%')).toBeInTheDocument();
        expect(screen.getByText('↑', { selector: '[aria-hidden="true"]' }))
            .toBeInTheDocument();
    });

    it('shows a negative trend', () => {
        render(<TrendIndicator changePercent="-8.2" />);

        expect(screen.getByText('−8.2%')).toBeInTheDocument();
        expect(screen.getByText('↓', { selector: '[aria-hidden="true"]' }))
            .toBeInTheDocument();
    });

    it('shows a neutral trend for zero', () => {
        render(<TrendIndicator changePercent="0" />);

        expect(screen.getByText('0%')).toBeInTheDocument();
        expect(screen.getByText('→', { selector: '[aria-hidden="true"]' }))
            .toBeInTheDocument();
    });

    it('uses bad status when an increase is undesirable', () => {
        const { container } = render(
            <TrendIndicator changePercent="10" goodDirection="down" />
        );

        expect(container.querySelector('.trend-indicator--bad'))
            .toBeInTheDocument();
    });

    it('uses good status when a decrease is desirable', () => {
        const { container } = render(
            <TrendIndicator changePercent="-10" goodDirection="down" />
        );

        expect(container.querySelector('.trend-indicator--good'))
            .toBeInTheDocument();
    });

    it('uses neutral status when direction is neutral', () => {
        const { container } = render(
            <TrendIndicator changePercent="10" goodDirection="neutral" />
        );

        expect(container.querySelector('.trend-indicator--neutral'))
            .toBeInTheDocument();
    });

    it('shows accessible text when previous data is unavailable', () => {
        render(<TrendIndicator changePercent={null} />);

        expect(screen.getAllByText('No previous data')).toHaveLength(2);
    });
});
