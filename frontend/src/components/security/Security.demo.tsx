
import { useState } from 'react';
import type { SecurityPolicy } from '../../types/security';
import {
    PolicyCard,
    SecurityNotice,
    SigningHelpCard,
    PublicKeyInput,
} from './index';

const demoPolicy: SecurityPolicy = {
    signatureMode: 'OFF',
    signaturesRequired: false,
    algorithm: 'RS256',
    clockToleranceSeconds: 300,
    minimumRsaBits: 2048,
    maximumRsaBits: 4096,
    recommendedRsaBits: 3072,
    maximumActiveKeys: 5,
    maximumLifetimeDays: 730,
    serverTimeUtc: '2026-12-06T09:00:00Z',
    protectedEndpoints: [
        'POST /api/v1/ledger/post',
        'POST /api/v1/invoices',
    ],
};

export default function SecurityDemo() {
    const [publicKeyPem, setPublicKeyPem] = useState('');

    return (
        <main className="security-settings">
            <header className="security-settings__header">
                <h1>Security Settings — Component Demo</h1>
                <p>
                    Preview of the LedgerGuard organization security settings.
                </p>
            </header>

            <PolicyCard policy={demoPolicy} />

            <section aria-labelledby="demo-member-heading">
                <h2 id="demo-member-heading">Member access preview</h2>
                <SecurityNotice />
            </section>

            <section aria-labelledby="demo-key-heading">
                <h2 id="demo-key-heading">Public key input preview</h2>
                <PublicKeyInput
                    value={publicKeyPem}
                    onChange={setPublicKeyPem}
                />
            </section>

            <SigningHelpCard />
        </main>
    );
}
