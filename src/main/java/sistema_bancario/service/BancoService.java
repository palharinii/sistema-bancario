package sistema_bancario.service;

import sistema_bancario.model.Conta;
import sistema_bancario.model.Transacao;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class BancoService {
    private final Map<Long, Conta> contas = new HashMap<>();
    private long id = 1;

    public Conta criarConta(String titular) {
        Conta conta = new Conta(id, titular);
        contas.put(id, conta);
        id++;
        return conta;
    }

    public Optional<Conta> consultarConta(long numero) {
        if(numero <= 0) return Optional.empty();
        return Optional.ofNullable(contas.get(numero));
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

        if(contaOrigem.equals(contaDestino)) {
            throw new IllegalArgumentException("A conta de origem e a conta de destino devem ser diferentes.");
        }

        // O débito valida o valor e o saldo antes de alterar a conta de origem.
        // O crédito registra a entrada correspondente no histórico da conta de destino.
        contaOrigem.debitarTransferencia(valor, contaDestino.getId());
        contaDestino.creditarTransferencia(valor, contaOrigem.getId());
    }

    public List<Transacao> consultarHistorico(long numero) {
        return buscarConta(numero).getHistorico();
    }

    private Conta buscarConta(long numero) {
        return consultarConta(numero)
                .orElseThrow(() -> new IllegalArgumentException("Conta não encontrada."));
    }
}