package sistema_bancario.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Conta {
    private final long id;
    private final String titular;
    private BigDecimal saldo;
    private final List<Transacao> historico = new ArrayList<>();

    public Conta(long id, String titular) {
        if(id <= 0) throw new IllegalArgumentException("O id da conta deve ser maior do que 0.");
        if(titular == null || titular.isBlank()) throw new IllegalArgumentException("O titular deve ser informado.");
        this.id = id;
        this.titular = titular.strip();
        this.saldo = BigDecimal.ZERO;
    }

    public long getId() {
        return id;
    }

    public String getTitular() {
        return titular;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public List<Transacao> getHistorico() {
        return List.copyOf(historico);
    }

    public void depositar(BigDecimal valor) {
        validarValor(valor);
        saldo = saldo.add(valor);
        registrarTransacao(TipoTransacao.DEPOSITO, valor, "Depósito realizado");
    }

    public void sacar(BigDecimal valor) {
        validarValor(valor);
        validarSaldo(valor);
        saldo = saldo.subtract(valor);
        registrarTransacao(TipoTransacao.SAQUE, valor, "Saque realizado");
    }

    public void debitarTransferencia(BigDecimal valor, long contaDestino) {
        validarValor(valor);
        validarSaldo(valor);
        saldo = saldo.subtract(valor);
        registrarTransacao(TipoTransacao.TRANSFERENCIA_ENVIADA, valor,
                "Transferência enviada para a conta " + contaDestino);
    }

    public void creditarTransferencia(BigDecimal valor, long contaOrigem) {
        validarValor(valor);
        saldo = saldo.add(valor);
        registrarTransacao(TipoTransacao.TRANSFERENCIA_RECEBIDA, valor,
                "Transferência recebida da conta " + contaOrigem);
    }

    private void validarSaldo(BigDecimal valor) {
        if(saldo.compareTo(valor) < 0) {
            throw new IllegalStateException("Saldo insuficiente para realizar a operação.");
        }
    }

    private void validarValor(BigDecimal valor) {
        if(valor == null) throw new IllegalArgumentException("O valor deve ser informado.");
        if(valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor deve ser maior do que zero.");
        }
    }

    private void registrarTransacao(TipoTransacao tipo, BigDecimal valor, String descricao) {
        historico.add(new Transacao(LocalDateTime.now(), tipo, valor, saldo, descricao));
    }

    @Override
    public boolean equals(Object objeto) {
        if(this == objeto) return true;
        if(!(objeto instanceof Conta outraConta)) return false;
        return id == outraConta.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}