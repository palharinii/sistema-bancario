package model;

import java.math.BigDecimal;
import java.util.Objects;

public class Conta {

    private final long numero;
    private final String titular;
    private BigDecimal saldo;

    public Conta(long numero, String titular) {
        if (numero <= 0) {
            throw new IllegalArgumentException("O número da conta deve ser positivo.");
        }

        if (titular == null || titular.isBlank()) {
            throw new IllegalArgumentException("O titular deve ser informado.");
        }

        this.numero = numero;
        this.titular = titular.trim();
        this.saldo = BigDecimal.ZERO;
    }

    public long getNumero() {
        return numero;
    }

    public String getTitular() {
        return titular;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) {
            return true;
        }
        if (!(objeto instanceof Conta outraConta)) {
            return false;
        }
        return numero == outraConta.numero;
    }

    @Override
    public int hashCode() {
        return Objects.hash(numero);
    }
}
