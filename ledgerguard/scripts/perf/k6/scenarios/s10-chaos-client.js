import http from 'k6/http';
import { check } from 'k6';

export const options = {
    vus: Number(__ENV.CHAOS_VUS || 25),
    duration: '3m',
};

const BASE_URL = __ENV.BASE_URL || 'http://127.0.0.1:8080';

export default function () {
    const idemKey = `idem-chaos-${__VU}-${__ITER}`;
    const payload = JSON.stringify({
        type: 'CHARGE',
        walletId: 'w-scale-2',
        amount: '5.00',
        currency: 'INR',
    });

    let res = null;
    for (let attempt = 1; attempt <= 3; attempt++) {
        res = http.post(`${BASE_URL}/api/v1/ledger/post`, payload, {
            headers: {
                'Content-Type': 'application/json',
                'X-Tenant-ID': 'orgA',
                'Idempotency-Key': idemKey,
                'X-Client-Request-Id': `req-${__VU}-${__ITER}-${attempt}`,
            },
            timeout: '10s',
        });
        if (res && res.status !== 0 && res.status < 500) {
            break;
        }
    }

    check(res, {
        'response received': (r) => r !== null,
    });
}