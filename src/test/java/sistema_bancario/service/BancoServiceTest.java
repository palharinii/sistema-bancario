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
    void prepararServico() {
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
        assertThrows(IllegalArgumentException.class,
                () -> bancoService.depositar(999, new BigDecimal("10.00")));
    }

    @Test
    void deveLancarExcecaoAoSacarDeContaInexistente() {
        assertThrows(IllegalArgumentException.class,
                () -> bancoService.sacar(999, new BigDecimal("10.00")));
    }

    @Test
    void deveTransferirValorEntreContas() {
        Conta origem = bancoService.criarConta("Ana");
        Conta destino = bancoService.criarConta("Carlos");
        bancoService.depositar(origem.getId(), new BigDecimal("100.00"));

        bancoService.transferir(origem.getId(), destino.getId(), new BigDecimal("35.00"));

        assertEquals(new BigDecimal("65.00"), origem.getSaldo());
        assertEquals(new BigDecimal("35.00"), destino.getSaldo());
    }

    @Test
    void naoDeveTransferirQuandoContaDeOrigemNaoExiste() {
        Conta destino = bancoService.criarConta("Carlos");

        assertThrows(IllegalArgumentException.class,
                () -> bancoService.transferir(999, destino.getId(), new BigDecimal("10.00")));
        assertEquals(BigDecimal.ZERO, destino.getSaldo());
    }

    @Test
    void naoDeveTransferirQuandoContaDeDestinoNaoExiste() {
        Conta origem = bancoService.criarConta("Ana");
        bancoService.depositar(origem.getId(), new BigDecimal("50.00"));

        assertThrows(IllegalArgumentException.class,
                () -> bancoService.transferir(origem.getId(), 999, new BigDecimal("10.00")));
        assertEquals(new BigDecimal("50.00"), origem.getSaldo());
    }

    @Test
    void naoDeveTransferirComSaldoInsuficiente() {
        Conta origem = bancoService.criarConta("Ana");
        Conta destino = bancoService.criarConta("Carlos");
        bancoService.depositar(origem.getId(), new BigDecimal("20.00"));

        assertThrows(IllegalStateException.class,
                () -> bancoService.transferir(origem.getId(), destino.getId(), new BigDecimal("30.00")));
        assertEquals(new BigDecimal("20.00"), origem.getSaldo());
        assertEquals(BigDecimal.ZERO, destino.getSaldo());
    }

    @Test
    void naoDevePermitirTransferenciaParaMesmaConta() {
        Conta conta = bancoService.criarConta("Ana");
        bancoService.depositar(conta.getId(), new BigDecimal("50.00"));

        assertThrows(IllegalArgumentException.class,
                () -> bancoService.transferir(conta.getId(), conta.getId(), new BigDecimal("10.00")));
        assertEquals(new BigDecimal("50.00"), conta.getSaldo());
    }

    @Test
    void naoDeveTransferirValorZeroOuNegativo() {
        Conta origem = bancoService.criarConta("Ana");
        Conta destino = bancoService.criarConta("Carlos");
        bancoService.depositar(origem.getId(), new BigDecimal("50.00"));

        assertThrows(IllegalArgumentException.class,
                () -> bancoService.transferir(origem.getId(), destino.getId(), BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class,
                () -> bancoService.transferir(origem.getId(), destino.getId(), new BigDecimal("-1.00")));
        assertEquals(new BigDecimal("50.00"), origem.getSaldo());
        assertEquals(BigDecimal.ZERO, destino.getSaldo());
    }

}
