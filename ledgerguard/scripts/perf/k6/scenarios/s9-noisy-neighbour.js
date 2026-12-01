import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = {
    scenarios: {
        noisy_charge_orgA: {
            executor: 'constant-arrival-rate',
            rate: Number(__ENV.KNEE_RPS || 50),
            timeUnit: '1s',
            duration: '2m',
            preAllocatedVUs: 50,
            exec: 'chargeOrgA',
        },
        steady_read_orgB: {
            executor: 'constant-arrival-rate',
            rate: 20,
            timeUnit: '1s',
            duration: '2m',
            preAllocatedVUs: 25,
            exec: 'readOrgB',
        },
    },
};

const BASE_URL = __ENV.BASE_URL || 'http://127.0.0.1:8080';

export function chargeOrgA() {
    const payload = JSON.stringify({
        type: 'CHARGE',
        walletId: 'w-scale-1',
        amount: '10.00',
        currency: 'INR',
    });
    const res = http.post(`${BASE_URL}/api/v1/ledger/post`, payload, {
        headers: {
            'Content-Type': 'application/json',
            'X-Tenant-ID': 'orgA',
            'Idempotency-Key': `idem-s9-${__VU}-${__ITER}`,
        },
    });
    check(res, { 'orgA charge non-5xx': (r) => r.status < 500 });
}

export function readOrgB() {
    const res = http.get(`${BASE_URL}/api/analytics/limits`, {
        headers: { 'X-Tenant-ID': 'orgB' },
    });
    check(res, { 'orgB read status 200': (r) => r.status === 200 });
    sleep(0.05);
}