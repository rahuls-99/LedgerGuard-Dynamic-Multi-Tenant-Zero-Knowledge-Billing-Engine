import { describe, it, expect } from 'vitest';
import { render, screen } from '@testing-library/react';
import { LimitCapRow } from './LimitCapRow';

describe('LimitCapRow', () => {
    it('renders the label and value', () => {
        render(
            <LimitCapRow
                label="Monthly cap"
                value="?10,000"
                enforced
            />
        );

        expect(screen.getByText('Monthly cap')).toBeInTheDocument();
        expect(screen.getByText('?10,000')).toBeInTheDocument();
    });

    it('renders an optional description', () => {
        render(
            <LimitCapRow
                label="Monthly cap"
                value="?10,000"
                description="Maximum monthly billing"
                enforced
            />
        );

        expect(
            screen.getByText('Maximum monthly billing')
        ).toBeInTheDocument();
    });

    it('identifies an enforced limit', () => {
        render(
            <LimitCapRow
                label="Monthly cap"
                value="?10,000"
                enforced
            />
        );

        expect(screen.getByText('Enforced limit')).toBeInTheDocument();
    });

    it('identifies an informational limit', () => {
        render(
            <LimitCapRow
                label="Monthly cap"
                value="?10,000"
                enforced={false}
            />
        );

        expect(screen.getByText('Informational limit')).toBeInTheDocument();
    });

    it('uses definition-list semantics', () => {
        const { container } = render(
            <LimitCapRow
                label="Monthly cap"
                value="?10,000"
                enforced
            />
        );

        expect(container.querySelector('dl')).not.toBeNull();
        expect(container.querySelector('dt')).not.toBeNull();
        expect(container.querySelector('dd')).not.toBeNull();
    });
});
