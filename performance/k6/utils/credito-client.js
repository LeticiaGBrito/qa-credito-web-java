
import http from 'k6/http';
import { ENV } from '../config/environment.js';

export function consultarHealth() {

    return http.get(
        `${ENV.BASE_URL}${ENV.ENDPOINTS.HEALTH}`,
        {
            headers: ENV.HEADERS,
            timeout: ENV.TIMEOUT,
            redirects: 0,
            tags: {
                name: 'GET /health'
            }
        }
    );
}

export function solicitarCredito(cenario) {

    return http.post(
        `${ENV.BASE_URL}${ENV.ENDPOINTS.ANALISE_CREDITO}`,
        JSON.stringify(cenario.payload),
        {
            headers: ENV.HEADERS,
            timeout: ENV.TIMEOUT,
            redirects: 0,
            tags: {
                name: 'POST /analises-credito',
                case_id: cenario.id
            }
        }
    );
}
