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
    @Test
    void naoDeveCriarContaComIdInvalido() {
        assertThrows(IllegalArgumentException.class, () -> new Conta(0, "João"));
        assertThrows(IllegalArgumentException.class, () -> new Conta(-1, "João"));
    }

    @Test
    void naoDeveCriarContaSemTitularValido() {
        assertThrows(IllegalArgumentException.class, () -> new Conta(1, null));
        assertThrows(IllegalArgumentException.class, () -> new Conta(1, "   "));
    }

    @Test
    void deveRemoverEspacosExtrasDoNomeDoTitular() {
        Conta contaComNomeEspacado = new Conta(2, "  Maria Silva  ");

        assertEquals("Maria Silva", contaComNomeEspacado.getTitular());
    }

    @Test
    void naoDeveAlterarHistoricoQuandoSaqueFalha() {
        assertThrows(IllegalStateException.class,
                () -> conta.sacar(new BigDecimal("10.00")));

        assertTrue(conta.getHistorico().isEmpty());
        assertEquals(BigDecimal.ZERO, conta.getSaldo());
    }


    @Test
    void naoDeveAceitarValorComMaisDeDuasCasasDecimais() {
        assertThrows(IllegalArgumentException.class,
                () -> conta.depositar(new BigDecimal("10.001")));
        assertEquals(BigDecimal.ZERO, conta.getSaldo());
        assertTrue(conta.getHistorico().isEmpty());
    }

    @Test
    void deveAceitarZerosDecimaisExcedentesQuandoValorEquivaleADuasCasas() {
        conta.depositar(new BigDecimal("10.000"));
        assertEquals(new BigDecimal("10.000"), conta.getSaldo());
    }

}
