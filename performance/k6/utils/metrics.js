
import {
    Counter,
    Rate,
    Trend
} from 'k6/metrics';

const solicitacoesTotal = new Counter(
    'credito_solicitacoes_total'
);

const aprovadasTotal = new Counter(
    'credito_aprovadas_total'
);

const reprovadasTotal = new Counter(
    'credito_reprovadas_total'
);

const respostasInesperadasTotal = new Counter(
    'credito_respostas_inesperadas_total'
);

const taxaSucesso = new Rate(
    'credito_taxa_sucesso'
);

const tempoResposta = new Trend(
    'credito_tempo_resposta',
    true
);

export function registrarMetricasCredito(
    response,
    body,
    sucesso
) {

    solicitacoesTotal.add(1);

    const respostaValida =
        response.status === 200 &&
        body !== null &&
        typeof body === 'object';

    const aprovada =
        respostaValida &&
        body.status === 'APROVADO';

    const reprovada =
        respostaValida &&
        body.status === 'REPROVADO';

    aprovadasTotal.add(
        aprovada ? 1 : 0
    );

    reprovadasTotal.add(
        reprovada ? 1 : 0
    );

    respostasInesperadasTotal.add(
        !aprovada && !reprovada ? 1 : 0
    );

    taxaSucesso.add(sucesso);

    if (
        response.status > 0 &&
        response.timings &&
        Number.isFinite(response.timings.duration)
    ) {

        tempoResposta.add(
            response.timings.duration
        );
    }
}
