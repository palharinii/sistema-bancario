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
        if (id <= 0) throw new IllegalArgumentException("O id da conta deve ser maior do que 0.");
        if (titular == null || titular.isBlank()) throw new IllegalArgumentException("O titular deve ser informado.");
        this.id = id;
        this.titular = titular.strip();
        this.saldo = BigDecimal.ZERO;
    }

    public long getId() { return id; }
    public String getTitular() { return titular; }
    public BigDecimal getSaldo() { return saldo; }

    public List<Transacao> getHistorico() {
        return List.copyOf(historico);
    }

    public void depositar(BigDecimal valor) {
        validarValor(valor);
        BigDecimal novoSaldo = saldo.add(valor);
        registrarOperacao(TipoTransacao.DEPOSITO, valor, novoSaldo, "Depósito realizado");
    }

    public void sacar(BigDecimal valor) {
        validarValor(valor);
        validarSaldo(valor);
        BigDecimal novoSaldo = saldo.subtract(valor);
        registrarOperacao(TipoTransacao.SAQUE, valor, novoSaldo, "Saque realizado");
    }

    /** Prepara o lançamento de saída sem alterar saldo ou histórico. */
    public Transacao prepararTransferenciaEnviada(BigDecimal valor, long contaDestino) {
        validarValor(valor);
        validarSaldo(valor);
        BigDecimal novoSaldo = saldo.subtract(valor);
        return new Transacao(LocalDateTime.now(), TipoTransacao.TRANSFERENCIA_ENVIADA,
                valor, novoSaldo, "Transferência enviada para a conta " + contaDestino);
    }

    /** Prepara o lançamento de entrada sem alterar saldo ou histórico. */
    public Transacao prepararTransferenciaRecebida(BigDecimal valor, long contaOrigem) {
        validarValor(valor);
        BigDecimal novoSaldo = saldo.add(valor);
        return new Transacao(LocalDateTime.now(), TipoTransacao.TRANSFERENCIA_RECEBIDA,
                valor, novoSaldo, "Transferência recebida da conta " + contaOrigem);
    }

    /** Efetiva um lançamento previamente validado. O histórico é gravado antes do saldo. */
    public void efetivarTransferencia(Transacao transacao) {
        historico.add(Objects.requireNonNull(transacao));
        saldo = transacao.saldoAposOperacao();
    }

    /** Reverte o último lançamento efetivado, caso a outra ponta da transferência falhe. */
    public void reverterTransferencia(Transacao transacao, BigDecimal saldoAnterior) {
        int ultimoIndice = historico.size() - 1;
        if (ultimoIndice < 0 || historico.get(ultimoIndice) != transacao) {
            throw new IllegalStateException("Não foi possível reverter o lançamento da transferência.");
        }
        historico.remove(ultimoIndice);
        saldo = saldoAnterior;
    }

    private void validarSaldo(BigDecimal valor) {
        if (saldo.compareTo(valor) < 0) {
            throw new IllegalStateException("Saldo insuficiente para realizar a operação.");
        }
    }

    private void validarValor(BigDecimal valor) {
        if (valor == null) throw new IllegalArgumentException("O valor deve ser informado.");
        if (valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor deve ser maior do que zero.");
        }
        ValidacaoMonetaria.validarDuasCasasDecimais(valor, "O valor");
    }

    private void registrarOperacao(TipoTransacao tipo, BigDecimal valor,
                                   BigDecimal novoSaldo, String descricao) {
        Transacao transacao = new Transacao(LocalDateTime.now(), tipo, valor, novoSaldo, descricao);
        historico.add(transacao);
        saldo = novoSaldo;
    }

    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) return true;
        if (!(objeto instanceof Conta outraConta)) return false;
        return id == outraConta.id;
    }

    @Override
    public int hashCode() { return Objects.hash(id); }
}
