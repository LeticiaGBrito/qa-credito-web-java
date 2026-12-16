
const LIMITES = Object.freeze({

    CHECKS: 'rate==1',

    HTTP_REQ_FAILED: 'rate==0',

    HTTP_REQ_DURATION: 'p(95)<500',

    CREDITO_TAXA_SUCESSO: 'rate==1',

    CREDITO_RESPOSTAS_INESPERADAS: 'count==0',

    CREDITO_TEMPO_RESPOSTA: 'p(95)<500'
});

export function obterThresholdsSmoke() {

    return {

        checks: [
            LIMITES.CHECKS
        ],

        http_req_failed: [
            LIMITES.HTTP_REQ_FAILED
        ],

        credito_taxa_sucesso: [
            LIMITES.CREDITO_TAXA_SUCESSO
        ],

        credito_respostas_inesperadas_total: [
            LIMITES.CREDITO_RESPOSTAS_INESPERADAS
        ]
    };
}

export function obterThresholdsPerformance() {

    return {

        ...obterThresholdsSmoke(),

        http_req_duration: [
            LIMITES.HTTP_REQ_DURATION
        ],

        credito_tempo_resposta: [
            LIMITES.CREDITO_TEMPO_RESPOSTA
        ]
    };
}

export function obterSummaryTrendStats() {

    return [
        'avg',
        'min',
        'med',
        'max',
        'p(90)',
        'p(95)',
        'p(99)'
    ];
}
