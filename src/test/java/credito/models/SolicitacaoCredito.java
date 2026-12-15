package credito.models;

import java.math.BigDecimal;

public final class SolicitacaoCredito {

    private final Integer idade;
    private final BigDecimal rendaMensal;
    private final BigDecimal valorSolicitado;

    public SolicitacaoCredito(
            Integer idade,
            BigDecimal rendaMensal,
            BigDecimal valorSolicitado) {

        this.idade = idade;
        this.rendaMensal = rendaMensal;
        this.valorSolicitado = valorSolicitado;
    }

    public Integer getIdade() {
        return idade;
    }

    public BigDecimal getRendaMensal() {
        return rendaMensal;
    }

    public BigDecimal getValorSolicitado() {
        return valorSolicitado;
    }
}