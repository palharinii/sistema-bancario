package service;

import br.com.bank.model.Conta;

import java.util.HashMap;
import java.util.Map;

public class BancoService {

    private final Map<Long, Conta> contas = new HashMap<>();
    private long proximoNumero = 1;

    public Conta criarConta(String titular) {
        Conta conta = new Conta(proximoNumero, titular);
        contas.put(proximoNumero, conta);
        proximoNumero++;

        return conta;
    }

    public Conta consultarConta(long numero) {
        if (numero <= 0) {
            return null;
        }

        return contas.get(numero);
    }
}
