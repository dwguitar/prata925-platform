import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = {
  stages: [
    { duration: '30s', target: 10 },
    { duration: '1m', target: 25 },
    { duration: '30s', target: 0 },
  ],
  thresholds: {
    http_req_failed: ['rate<0.05'],
    http_req_duration: ['p(95)<800'],
  },
};

const BASE = __ENV.API_BASE || 'http://localhost:8080';

export default function () {
  const collections = ['nordestina-chic', 'mar-conexao', 'fe-tradicao'];
  const slug = collections[Math.floor(Math.random() * collections.length)];

  const listRes = http.get(`${BASE}/api/v1/catalog/collections/${slug}/products`);
  check(listRes, {
    'collection products 200': (r) => r.status === 200,
  });

  const searchRes = http.get(`${BASE}/api/v1/search?q=colar&limit=10`);
  check(searchRes, {
    'search 200': (r) => r.status === 200,
  });

  sleep(1);
}
