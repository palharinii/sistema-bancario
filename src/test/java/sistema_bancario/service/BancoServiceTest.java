package sistema_bancario.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sistema_bancario.model.Conta;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class BancoServiceTest {
    private BancoService bancoService;

    @BeforeEach
    void prepararBancoService() {
        bancoService = new BancoService();
    }

    @Test
    void deveCriarContaComIdentificadorSequencial() {
        Conta primeira = bancoService.criarConta("Ana");
        Conta segunda = bancoService.criarConta("Carlos");

        assertEquals(1, primeira.getId());
        assertEquals(2, segunda.getId());
    }

    @Test
    void deveConsultarContaExistente() {
        Conta criada = bancoService.criarConta("Ana");
        Optional<Conta> resultado = bancoService.consultarConta(criada.getId());

        assertTrue(resultado.isPresent());
        assertEquals(criada, resultado.get());
    }

    @Test
    void deveRetornarOptionalVazioParaContaInexistente() {
        Optional<Conta> resultado = bancoService.consultarConta(999);
        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveRealizarDepositoNaConta() {
        Conta conta = bancoService.criarConta("Ana");
        bancoService.depositar(conta.getId(), new BigDecimal("80.00"));

        assertEquals(new BigDecimal("80.00"), conta.getSaldo());
    }

    @Test
    void deveRealizarSaqueNaConta() {
        Conta conta = bancoService.criarConta("Ana");
        bancoService.depositar(conta.getId(), new BigDecimal("80.00"));
        bancoService.sacar(conta.getId(), new BigDecimal("25.00"));

        assertEquals(new BigDecimal("55.00"), conta.getSaldo());
    }

    @Test
    void deveLancarExcecaoAoDepositarEmContaInexistente() {
        assertThrows(IllegalArgumentException.class, () -> bancoService.depositar(999, new BigDecimal("10.00")));
    }

    @Test
    void deveLancarExcecaoAoSacarDeContaInexistente() {
        assertThrows(IllegalArgumentException.class, () -> bancoService.sacar(999, new BigDecimal("10.00")));
    }
}