
import { sleep } from 'k6';
import { SharedArray } from 'k6/data';
import exec from 'k6/execution';

import {
    obterThresholdsPerformance,
    obterSummaryTrendStats
} from '../config/thresholds.js';

import {
    solicitarCredito
} from '../utils/credito-client.js';

import {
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

export const options = {

    scenarios: {

        stress_test: {

            executor: 'ramping-vus',

            startVUs: 0,

            stages: [
                { duration: '20s', target: 10 },
                { duration: '20s', target: 10 },
                { duration: '20s', target: 25 },
                { duration: '20s', target: 25 },
                { duration: '20s', target: 50 },
                { duration: '30s', target: 50 },
                { duration: '20s', target: 0 }
            ],

            gracefulRampDown: '30s',

            gracefulStop: '30s'
        }
    },

    thresholds: obterThresholdsPerformance(),

    summaryTrendStats: obterSummaryTrendStats(),

    tags: {
        test_type: 'stress',
        application: 'credito-web-java'
    }
};

export default function () {

    const indice =
        exec.scenario.iterationInTest %
        solicitacoes.length;

    const cenario = solicitacoes[indice];

    const response = solicitarCredito(cenario);

    validarAnaliseCredito(
        response,
        cenario
    );

    sleep(1);
}
