
import { check } from 'k6';

import {
    registrarMetricasCredito
} from './metrics.js';

function obterJson(response) {

    try {

        return response.json();

    } catch (erro) {

        return null;
    }
}

export function validarHealth(response) {

    const body = obterJson(response);

    return check(response, {

        'Health - HTTP 200': (r) =>
            r.status === 200,

        'Health - Status UP': () =>
            body !== null &&
            body.status === 'UP'
    });
}

export function validarAnaliseCredito(
    response,
    cenario
) {

    const body = obterJson(response);

    const esperado = cenario.esperado;

    const sucesso = check(response, {

        'Credito - Status HTTP correto': (r) =>
            r.status === esperado.statusHttp,

        'Credito - JSON valido': () =>
            body !== null &&
            typeof body === 'object' &&
            !Array.isArray(body),

        'Credito - Status correto': () =>
            body !== null &&
            body.status === esperado.status,

        'Credito - Motivos corretos': () =>
            body !== null &&
            Array.isArray(body.motivos) &&
            JSON.stringify(
                [...body.motivos].sort()
            ) ===
            JSON.stringify(
                [...esperado.motivos].sort()
            )

    }, {
        case_id: cenario.id
    });

    registrarMetricasCredito(
        response,
        body,
        sucesso
    );

    return sucesso;
}
