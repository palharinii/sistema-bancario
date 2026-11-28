package sistema_bancario.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public record Transacao(
        LocalDateTime dataHora,
        TipoTransacao tipo,
        BigDecimal valor,
        BigDecimal saldoAposOperacao,
        String descricao
) {
    public Transacao {
        Objects.requireNonNull(dataHora, "A data e hora da transação devem ser informadas.");
        Objects.requireNonNull(tipo, "O tipo da transação deve ser informado.");
        Objects.requireNonNull(valor, "O valor da transação deve ser informado.");
        Objects.requireNonNull(saldoAposOperacao, "O saldo após a operação deve ser informado.");
        Objects.requireNonNull(descricao, "A descrição da transação deve ser informada.");

        if (valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor da transação deve ser maior do que zero.");
        }
        if (saldoAposOperacao.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("O saldo após a operação não pode ser negativo.");
        }
        ValidacaoMonetaria.validarDuasCasasDecimais(valor, "O valor da transação");
        ValidacaoMonetaria.validarDuasCasasDecimais(saldoAposOperacao, "O saldo após a operação");
        if (descricao.isBlank()) {
            throw new IllegalArgumentException("A descrição da transação não pode estar vazia.");
        }
    }
}
