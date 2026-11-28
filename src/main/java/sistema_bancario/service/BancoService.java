package sistema_bancario.service;

import sistema_bancario.model.Conta;
import sistema_bancario.model.Transacao;
import sistema_bancario.repository.ContaRepository;
import sistema_bancario.repository.InMemoryContaRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class BancoService {
    private final ContaRepository contaRepository;
    private long proximoId = 1;

    /** Cria o serviço com o repositório em memória padrão. */
    public BancoService() {
        this(new InMemoryContaRepository());
    }

    /** Permite fornecer outra implementação do repositório. */
    public BancoService(ContaRepository contaRepository) {
        if (contaRepository == null) {
            throw new IllegalArgumentException("O repositório de contas deve ser informado.");
        }
        this.contaRepository = contaRepository;
    }

    public Conta criarConta(String titular) {
        Conta conta = new Conta(proximoId, titular);
        contaRepository.salvar(conta);
        proximoId++;
        return conta;
    }

    public Optional<Conta> consultarConta(long numero) {
        if (numero <= 0) return Optional.empty();
        return contaRepository.buscarPorId(numero);
    }

    public void depositar(long numero, BigDecimal valor) {
        buscarConta(numero).depositar(valor);
    }

    public void sacar(long numero, BigDecimal valor) {
        buscarConta(numero).sacar(valor);
    }

    public void transferir(long numeroOrigem, long numeroDestino, BigDecimal valor) {
        Conta contaOrigem = buscarConta(numeroOrigem);
        Conta contaDestino = buscarConta(numeroDestino);

        if (contaOrigem.equals(contaDestino)) {
            throw new IllegalArgumentException("A conta de origem e a conta de destino devem ser diferentes.");
        }

        // Prepara os dois lançamentos antes de alterar qualquer conta.
        Transacao saida = contaOrigem.prepararTransferenciaEnviada(valor, contaDestino.getId());
        Transacao entrada = contaDestino.prepararTransferenciaRecebida(valor, contaOrigem.getId());
        BigDecimal saldoOrigemAnterior = contaOrigem.getSaldo();

        boolean saidaEfetivada = false;
        try {
            contaOrigem.efetivarTransferencia(saida);
            saidaEfetivada = true;
            contaDestino.efetivarTransferencia(entrada);
        } catch (RuntimeException | Error falha) {
            if (saidaEfetivada) {
                contaOrigem.reverterTransferencia(saida, saldoOrigemAnterior);
            }
            throw falha;
        }
    }

    public List<Transacao> consultarHistorico(long numero) {
        return buscarConta(numero).getHistorico();
    }

    private Conta buscarConta(long numero) {
        return consultarConta(numero)
                .orElseThrow(() -> new IllegalArgumentException("Conta não encontrada."));
    }
}
