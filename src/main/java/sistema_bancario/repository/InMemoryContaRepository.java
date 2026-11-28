package sistema_bancario.repository;

import sistema_bancario.model.Conta;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryContaRepository implements ContaRepository {
    private final Map<Long, Conta> contas = new HashMap<>();

    @Override
    public void salvar(Conta conta) {
        if(conta == null) {
            throw new IllegalArgumentException("A conta deve ser informada.");
        }

        contas.put(conta.getId(), conta);
    }

    @Override
    public Optional<Conta> buscarPorId(long id) {
        if(id <= 0) {
            return Optional.empty();
        }

        return Optional.ofNullable(contas.get(id));
    }
}