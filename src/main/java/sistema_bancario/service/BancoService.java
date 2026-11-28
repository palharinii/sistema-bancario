package sistema_bancario.service;

import sistema_bancario.model.Conta;

import java.math.BigDecimal;
import java.util.HashMap;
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

        contaOrigem.sacar(valor);
        contaDestino.depositar(valor);
    }

    private Conta buscarConta(long numero) {
        return consultarConta(numero)
                .orElseThrow(() -> new IllegalArgumentException("Conta não encontrada."));
    }
}