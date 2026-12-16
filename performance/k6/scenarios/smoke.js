
import { sleep } from 'k6';
import { SharedArray } from 'k6/data';

import {
    obterThresholdsSmoke
} from '../config/thresholds.js';

import {
    consultarHealth,
    solicitarCredito
} from '../utils/credito-client.js';

import {
    validarHealth,
    validarAnaliseCredito
} from '../utils/checks.js';

const solicitacoes = new SharedArray(
    'solicitacoes',
    function () {
        return JSON.parse(
            open('../data/solicitacoes.json')
        );
    }
);

const gerarRelatorioHtml =
    __ENV.GERAR_RELATORIO_HTML === 'true';

export const options = {

    vus: 1,

    iterations: 1,

    thresholds: obterThresholdsSmoke()
};

export default function () {

    const healthResponse = consultarHealth();

    validarHealth(healthResponse);

    solicitacoes.forEach(function (cenario) {

        const response = solicitarCredito(cenario);

        const sucesso = validarAnaliseCredito(
            response,
            cenario
        );

        console.log(
            `${cenario.id} | ` +
            `HTTP ${response.status} | ` +
            `${sucesso ? 'PASSED' : 'FAILED'}`
        );
    });

    if (gerarRelatorioHtml) {

        sleep(5);
    }
}
