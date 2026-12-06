
import { describe, it, expect } from 'vitest';
import { publicKeyCheck } from './publicKeyCheck';

const validPublicKey = [
    '-----BEGIN PUBLIC KEY-----',
    'MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA',
    '-----END PUBLIC KEY-----',
].join('\n');

describe('publicKeyCheck', () => {
    it('accepts a correctly formatted public key PEM', () => {
        expect(publicKeyCheck(validPublicKey).valid).toBe(true);
    });

    it('accepts Windows CRLF line endings', () => {
        const pem = validPublicKey.replace(/\n/g, '\r\n');
        expect(publicKeyCheck(pem).valid).toBe(true);
    });

    it('blocks private keys', () => {
        const result = publicKeyCheck(
            '-----BEGIN PRIVATE KEY-----\nsecret\n-----END PRIVATE KEY-----'
        );

        expect(result.valid).toBe(false);
        expect(result.message).toContain('Do not paste it here');
    });

    it('blocks RSA private keys', () => {
        const result = publicKeyCheck(
            '-----BEGIN RSA PRIVATE KEY-----\nsecret\n-----END RSA PRIVATE KEY-----'
        );

        expect(result.valid).toBe(false);
        expect(result.message).toContain('compromised');
    });

    it('blocks certificates', () => {
        const result = publicKeyCheck(
            '-----BEGIN CERTIFICATE-----\ndata\n-----END CERTIFICATE-----'
        );

        expect(result.valid).toBe(false);
        expect(result.message).toContain('Do not paste it here');
    });

    it('rejects empty input', () => {
        expect(publicKeyCheck('').valid).toBe(false);
    });

    it('rejects input larger than 4 KB', () => {
        expect(publicKeyCheck('a'.repeat(4097)).message).toContain('4 KB');
    });

    it('rejects missing PEM boundaries', () => {
        expect(publicKeyCheck('not a PEM key').valid).toBe(false);
    });

    it('rejects multiple public key blocks', () => {
        expect(
            publicKeyCheck(`${validPublicKey}\n${validPublicKey}`).valid
        ).toBe(false);
    });

    it('rejects text outside the PEM block', () => {
        expect(
            publicKeyCheck(`extra text\n${validPublicKey}`).valid
        ).toBe(false);
    });

    it('rejects incorrectly ordered PEM boundaries', () => {
        const pem = [
            '-----END PUBLIC KEY-----',
            'MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA',
            '-----BEGIN PUBLIC KEY-----',
        ].join('\n');

        expect(publicKeyCheck(pem).valid).toBe(false);
    });

    it('rejects invalid characters in the PEM body', () => {
        const pem = [
            '-----BEGIN PUBLIC KEY-----',
            'invalid@characters!',
            '-----END PUBLIC KEY-----',
        ].join('\n');

        expect(publicKeyCheck(pem).valid).toBe(false);
    });
});
