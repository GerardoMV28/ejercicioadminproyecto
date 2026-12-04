import http from 'k6/http';
import { check, sleep } from 'k6';

const FRONTEND_URL = (__ENV.FRONTEND_URL || 'http://localhost:9080').replace(/\/$/, '');
const BACKEND_URL = (__ENV.BACKEND_URL || 'http://localhost:8081').replace(/\/$/, '');

export const options = {
  vus: 3,
  duration: '15s',
  thresholds: {
    http_req_failed: ['rate<0.01'],
    http_req_duration: ['p(95)<2000'],
  },
};

export default function () {
  const be = http.get(`${BACKEND_URL}/actuator/health`);
  check(be, { 'backend health 200': (r) => r.status === 200 });

  const fe = http.get(`${FRONTEND_URL}/actuator/health`);
  check(fe, { 'frontend health 200': (r) => r.status === 200 });

  sleep(1);
}
