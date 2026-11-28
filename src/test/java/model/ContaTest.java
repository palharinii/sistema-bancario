package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sistema_bancario.model.Conta;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ContaTest {

    private Conta conta;

    @BeforeEach
    void prepararConta() {
        conta = new Conta(1, "João");
    }

    @Test
    void deveIniciarComSaldoZero() {
        assertEquals(BigDecimal.ZERO, conta.getSaldo());
    }

    @Test
    void deveDepositarValorPositivo() {
        conta.depositar(new BigDecimal("100.00"));

        assertEquals(new BigDecimal("100.00"), conta.getSaldo());
    }

    @Test
    void naoDeveDepositarValorZero() {
        assertThrows(IllegalArgumentException.class,
                () -> conta.depositar(BigDecimal.ZERO));

        assertEquals(BigDecimal.ZERO, conta.getSaldo());
    }

    @Test
    void naoDeveDepositarValorNegativo() {
        assertThrows(IllegalArgumentException.class,
                () -> conta.depositar(new BigDecimal("-10.00")));

        assertEquals(BigDecimal.ZERO, conta.getSaldo());
    }

    @Test
    void naoDeveDepositarValorNulo() {
        assertThrows(IllegalArgumentException.class,
                () -> conta.depositar(null));

        assertEquals(BigDecimal.ZERO, conta.getSaldo());
    }

    @Test
    void deveSacarQuandoExisteSaldoSuficiente() {
        conta.depositar(new BigDecimal("100.00"));

        conta.sacar(new BigDecimal("35.00"));

        assertEquals(new BigDecimal("65.00"), conta.getSaldo());
    }

    @Test
    void naoDeveSacarQuandoNaoExisteSaldoSuficiente() {
        conta.depositar(new BigDecimal("30.00"));

        assertThrows(IllegalStateException.class,
                () -> conta.sacar(new BigDecimal("50.00")));

        assertEquals(new BigDecimal("30.00"), conta.getSaldo());
    }

    @Test
    void naoDeveSacarValorZero() {
        assertThrows(IllegalArgumentException.class,
                () -> conta.sacar(BigDecimal.ZERO));

        assertEquals(BigDecimal.ZERO, conta.getSaldo());
    }
}
