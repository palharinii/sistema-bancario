package sistema_bancario.repository;

import sistema_bancario.model.Conta;

import java.util.Optional;

public interface ContaRepository {
    void salvar(Conta conta);
    Optional<Conta> buscarPorId(long id);
}