import http from 'k6/http';
import { check, group, sleep } from 'k6';
import { Trend } from 'k6/metrics';

const FRONTEND_URL = (__ENV.FRONTEND_URL || 'http://localhost:9080').replace(/\/$/, '');
const BACKEND_URL = (__ENV.BACKEND_URL || 'http://localhost:8081').replace(/\/$/, '');
const SUMMARY_OUT = __ENV.SUMMARY_OUT || 'docs/evidencias/rendimiento/k6_summary.json';

const healthLatency = new Trend('endpoint_health_duration', true);
const homeLatency = new Trend('endpoint_frontend_home_duration', true);
const loginLatency = new Trend('endpoint_login_e2e_duration', true);
const projectsLatency = new Trend('endpoint_projects_api_duration', true);

export const options = {
  stages: [
    { duration: '10s', target: 5 },
    { duration: '20s', target: 12 },
    { duration: '15s', target: 18 },
    { duration: '10s', target: 0 },
  ],
  thresholds: {
    http_req_failed: ['rate<0.05'],
    http_req_duration: ['p(95)<2500'],
    checks: ['rate>0.95'],
    endpoint_login_e2e_duration: ['p(95)<2500'],
  },
};

export default function () {
  const jsonHeaders = { headers: { 'Content-Type': 'application/json' } };

  group('1. Health Checks (Backend + MySQL y Frontend)', () => {
    const resBe = http.get(`${BACKEND_URL}/actuator/health`, { tags: { endpoint: 'backend_health' } });
    healthLatency.add(resBe.timings.duration);
    check(resBe, {
      'Backend /actuator/health retorna 200': (r) => r.status === 200,
      'Backend + MySQL en estado UP': (r) => r.body && r.body.includes('"UP"'),
    });

    const resFe = http.get(`${FRONTEND_URL}/actuator/health`, { tags: { endpoint: 'frontend_health' } });
    healthLatency.add(resFe.timings.duration);
    check(resFe, {
      'Frontend /actuator/health retorna 200': (r) => r.status === 200,
      'Header X-Correlation-Id presente': (r) => Boolean(r.headers['X-Correlation-Id'] || r.headers['x-correlation-id']),
    });
  });

  group('2. Navegacion Web Frontend', () => {
    const resHome = http.get(`${FRONTEND_URL}/login`, { tags: { endpoint: 'frontend_login_page' } });
    homeLatency.add(resHome.timings.duration);
    check(resHome, {
      'GET /login retorna 200': (r) => r.status === 200,
    });
  });

  group('3. Flujo Integrado E2E Login (Frontend -> Backend -> MySQL)', () => {
    const payload = JSON.stringify({
      correo_electronico: __ENV.DEMO_EMAIL || 'demo@adminproyectos.edu.mx',
      contrasena: __ENV.DEMO_PASS || 'demo2026',
    });
    const resLogin = http.post(`${FRONTEND_URL}/verificarLogin`, payload, {
      headers: { 'Content-Type': 'application/json' },
      tags: { endpoint: 'login_e2e' },
    });
    loginLatency.add(resLogin.timings.duration);
    check(resLogin, {
      'POST /verificarLogin retorna 200': (r) => r.status === 200,
      'Respuesta JSON valida': (r) => r.body && r.body.includes('nombre'),
    });
  });

  group('4. Consulta REST de Proyectos (Backend -> MySQL)', () => {
    const resProj = http.post(`${BACKEND_URL}/buscarProyectos`, '{}', {
      ...jsonHeaders,
      tags: { endpoint: 'buscar_proyectos' },
    });
    projectsLatency.add(resProj.timings.duration);
    check(resProj, {
      'POST /buscarProyectos retorna 200': (r) => r.status === 200,
      'Retorna arreglo JSON': (r) => r.body && r.body.trim().startsWith('['),
    });
  });

  sleep(0.5);
}

export function handleSummary(data) {
  return {
    [SUMMARY_OUT]: JSON.stringify(data, null, 2),
  };
}
