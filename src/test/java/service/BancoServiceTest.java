package service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sistema_bancario.model.Conta;
import sistema_bancario.model.TipoTransacao;
import sistema_bancario.model.Transacao;
import sistema_bancario.service.BancoService;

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


    @Test
    void deveRegistrarDepositoESaqueNoHistorico() {
        Conta conta = bancoService.criarConta("Ana");

        bancoService.depositar(conta.getId(), new BigDecimal("100.00"));
        bancoService.sacar(conta.getId(), new BigDecimal("30.00"));

        var historico = bancoService.consultarHistorico(conta.getId());
        assertEquals(2, historico.size());
        assertEquals(TipoTransacao.DEPOSITO, historico.get(0).tipo());
        assertEquals(new BigDecimal("100.00"), historico.get(0).saldoAposOperacao());
        assertEquals(TipoTransacao.SAQUE, historico.get(1).tipo());
        assertEquals(new BigDecimal("70.00"), historico.get(1).saldoAposOperacao());
    }

    @Test
    void deveRegistrarTransferenciaNoHistoricoDasDuasContas() {
        Conta origem = bancoService.criarConta("Ana");
        Conta destino = bancoService.criarConta("Carlos");
        bancoService.depositar(origem.getId(), new BigDecimal("100.00"));

        bancoService.transferir(origem.getId(), destino.getId(), new BigDecimal("40.00"));

        var historicoOrigem = bancoService.consultarHistorico(origem.getId());
        var historicoDestino = bancoService.consultarHistorico(destino.getId());
        Transacao enviada = historicoOrigem.get(1);
        Transacao recebida = historicoDestino.get(0);

        assertEquals(TipoTransacao.TRANSFERENCIA_ENVIADA, enviada.tipo());
        assertEquals(TipoTransacao.TRANSFERENCIA_RECEBIDA, recebida.tipo());
        assertEquals(new BigDecimal("60.00"), enviada.saldoAposOperacao());
        assertEquals(new BigDecimal("40.00"), recebida.saldoAposOperacao());
        assertTrue(enviada.descricao().contains("2"));
        assertTrue(recebida.descricao().contains("1"));
    }

    @Test
    void naoDeveRegistrarOperacaoQueFalhou() {
        Conta conta = bancoService.criarConta("Ana");

        assertThrows(IllegalArgumentException.class,
                () -> bancoService.depositar(conta.getId(), BigDecimal.ZERO));
        assertThrows(IllegalStateException.class,
                () -> bancoService.sacar(conta.getId(), new BigDecimal("10.00")));

        assertTrue(bancoService.consultarHistorico(conta.getId()).isEmpty());
    }

    @Test
    void historicoRetornadoNaoDevePermitirAlteracoes() {
        Conta conta = bancoService.criarConta("Ana");
        bancoService.depositar(conta.getId(), new BigDecimal("10.00"));

        assertThrows(UnsupportedOperationException.class,
                () -> bancoService.consultarHistorico(conta.getId()).clear());
        assertEquals(1, bancoService.consultarHistorico(conta.getId()).size());
    }

    @Test
    void deveLancarExcecaoAoConsultarHistoricoDeContaInexistente() {
        assertThrows(IllegalArgumentException.class,
                () -> bancoService.consultarHistorico(999));
    }

    @Test
    void deveRetornarOptionalVazioParaNumeroDeContaInvalido() {
        assertTrue(bancoService.consultarConta(0).isEmpty());
        assertTrue(bancoService.consultarConta(-1).isEmpty());
    }

    @Test
    void criacaoInvalidaNaoDeveConsumirIdentificador() {
        assertThrows(IllegalArgumentException.class,
                () -> bancoService.criarConta("   "));

        Conta conta = bancoService.criarConta("Ana");
        assertEquals(1, conta.getId());
    }

    @Test
    void naoDeveAlterarSaldoNemHistoricoQuandoDepositoFalha() {
        Conta conta = bancoService.criarConta("Ana");

        assertThrows(IllegalArgumentException.class,
                () -> bancoService.depositar(conta.getId(), new BigDecimal("-5.00")));

        assertEquals(BigDecimal.ZERO, conta.getSaldo());
        assertTrue(bancoService.consultarHistorico(conta.getId()).isEmpty());
    }

    @Test
    void transferenciaInvalidaNaoDeveAlterarSaldosNemHistoricos() {
        Conta origem = bancoService.criarConta("Ana");
        Conta destino = bancoService.criarConta("Carlos");
        bancoService.depositar(origem.getId(), new BigDecimal("25.00"));

        assertThrows(IllegalArgumentException.class,
                () -> bancoService.transferir(origem.getId(), destino.getId(), null));

        assertEquals(new BigDecimal("25.00"), origem.getSaldo());
        assertEquals(BigDecimal.ZERO, destino.getSaldo());
        assertEquals(1, bancoService.consultarHistorico(origem.getId()).size());
        assertTrue(bancoService.consultarHistorico(destino.getId()).isEmpty());
    }


    @Test
    void naoDeveAceitarTransferenciaComMaisDeDuasCasasDecimais() {
        Conta origem = bancoService.criarConta("Ana");
        Conta destino = bancoService.criarConta("Carlos");
        bancoService.depositar(origem.getId(), new BigDecimal("50.00"));

        assertThrows(IllegalArgumentException.class,
                () -> bancoService.transferir(origem.getId(), destino.getId(), new BigDecimal("10.001")));

        assertEquals(new BigDecimal("50.00"), origem.getSaldo());
        assertEquals(BigDecimal.ZERO, destino.getSaldo());
        assertEquals(1, bancoService.consultarHistorico(origem.getId()).size());
        assertTrue(bancoService.consultarHistorico(destino.getId()).isEmpty());
    }

    @Test
    void preparacaoDaTransferenciaNaoDeveAlterarSaldosNemHistoricos() {
        Conta origem = bancoService.criarConta("Ana");
        Conta destino = bancoService.criarConta("Carlos");
        bancoService.depositar(origem.getId(), new BigDecimal("50.00"));

        Transacao saida = origem.prepararTransferenciaEnviada(new BigDecimal("15.00"), destino.getId());
        Transacao entrada = destino.prepararTransferenciaRecebida(new BigDecimal("15.00"), origem.getId());

        assertEquals(new BigDecimal("50.00"), origem.getSaldo());
        assertEquals(BigDecimal.ZERO, destino.getSaldo());
        assertEquals(1, origem.getHistorico().size());
        assertTrue(destino.getHistorico().isEmpty());
        assertEquals(new BigDecimal("35.00"), saida.saldoAposOperacao());
        assertEquals(new BigDecimal("15.00"), entrada.saldoAposOperacao());
    }

}
