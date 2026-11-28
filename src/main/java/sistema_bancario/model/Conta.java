package sistema_bancario.model;

import java.math.BigDecimal;
import java.util.Objects;

public class Conta {
    private final long id;
    private final String titular;
    private BigDecimal saldo;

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

    public void depositar(BigDecimal valor) {
        validarValor(valor);
        saldo = saldo.add(valor);
    }

    public void sacar(BigDecimal valor) {
        validarValor(valor);

        if(saldo.compareTo(valor) < 0) {
            throw new IllegalStateException("Saldo insuficiente para realizar o saque.");
        }

        saldo = saldo.subtract(valor);
    }

    private void validarValor(BigDecimal valor) {
        if(valor == null) throw new IllegalArgumentException("O valor deve ser informado.");
        if(valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor deve ser maior do que zero.");
        }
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