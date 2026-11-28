package model;

import org.junit.jupiter.api.Test;
import sistema_bancario.model.TipoTransacao;
import sistema_bancario.model.Transacao;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TransacaoTest {

    @Test
    void deveCriarTransacaoComDadosValidos() {
        assertDoesNotThrow(() -> new Transacao(
                LocalDateTime.now(), TipoTransacao.DEPOSITO,
                new BigDecimal("10.00"), new BigDecimal("10.00"), "Depósito realizado"));
    }

    @Test
    void naoDeveAceitarValorNulo() {
        assertThrows(NullPointerException.class, () -> new Transacao(
                LocalDateTime.now(), TipoTransacao.DEPOSITO,
                null, new BigDecimal("10.00"), "Depósito realizado"));
    }

    @Test
    void naoDeveAceitarValorZeroOuNegativo() {
        assertThrows(IllegalArgumentException.class, () -> new Transacao(
                LocalDateTime.now(), TipoTransacao.DEPOSITO,
                BigDecimal.ZERO, BigDecimal.ZERO, "Depósito realizado"));
        assertThrows(IllegalArgumentException.class, () -> new Transacao(
                LocalDateTime.now(), TipoTransacao.DEPOSITO,
                new BigDecimal("-1.00"), BigDecimal.ZERO, "Depósito realizado"));
    }

    @Test
    void naoDeveAceitarSaldoAposOperacaoNegativo() {
        assertThrows(IllegalArgumentException.class, () -> new Transacao(
                LocalDateTime.now(), TipoTransacao.SAQUE,
                new BigDecimal("10.00"), new BigDecimal("-1.00"), "Saque realizado"));
    }

    @Test
    void naoDeveAceitarDescricaoVazia() {
        assertThrows(IllegalArgumentException.class, () -> new Transacao(
                LocalDateTime.now(), TipoTransacao.DEPOSITO,
                new BigDecimal("10.00"), new BigDecimal("10.00"), "   "));
    }

    @Test
    void naoDeveAceitarValorComMaisDeDuasCasasDecimais() {
        assertThrows(IllegalArgumentException.class, () -> new Transacao(
                LocalDateTime.now(), TipoTransacao.DEPOSITO,
                new BigDecimal("10.001"), new BigDecimal("10.001"), "Depósito realizado"));
    }

    @Test
    void naoDeveAceitarSaldoComMaisDeDuasCasasDecimais() {
        assertThrows(IllegalArgumentException.class, () -> new Transacao(
                LocalDateTime.now(), TipoTransacao.DEPOSITO,
                new BigDecimal("10.00"), new BigDecimal("10.001"), "Depósito realizado"));
    }

}
