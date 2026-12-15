
const BASE_URL = (
    __ENV.BASE_URL || 'http://127.0.0.1:8080'
).replace(/\/+$/, '');

export const ENV = Object.freeze({

    BASE_URL: BASE_URL,

    ENDPOINTS: Object.freeze({
        HEALTH: '/health',
        ANALISE_CREDITO: '/analises-credito',
        SIMULADOR: '/simulador'
    }),

    HEADERS: Object.freeze({
        'Content-Type': 'application/json',
        'Accept': 'application/json'
    }),

    TIMEOUT: __ENV.REQUEST_TIMEOUT || '30s'
});
