package credito.builders;

import credito.models.SolicitacaoCredito;

import java.math.BigDecimal;

public class SolicitacaoCreditoBuilder {

    private Integer idade = 30;

    private BigDecimal rendaMensal =
            new BigDecimal("3000.00");

    private BigDecimal valorSolicitado =
            new BigDecimal("10000.00");

    public SolicitacaoCreditoBuilder comIdade(Integer idade) {
        this.idade = idade;
        return this;
    }

    public SolicitacaoCreditoBuilder comRendaMensal(String rendaMensal) {
        this.rendaMensal = rendaMensal == null
                ? null
                : new BigDecimal(rendaMensal);

        return this;
    }

    public SolicitacaoCreditoBuilder comValorSolicitado(String valorSolicitado) {
        this.valorSolicitado = valorSolicitado == null
                ? null
                : new BigDecimal(valorSolicitado);

        return this;
    }

    public SolicitacaoCredito build() {
        return new SolicitacaoCredito(
                idade,
                rendaMensal,
                valorSolicitado
        );
    }
}