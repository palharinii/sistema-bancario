package repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sistema_bancario.model.Conta;
import sistema_bancario.repository.InMemoryContaRepository;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryContaRepositoryTest {
    private InMemoryContaRepository repository;

    @BeforeEach
    void prepararRepositorio() {
        repository = new InMemoryContaRepository();
    }

    @Test
    void deveSalvarEConsultarConta() {
        Conta conta = new Conta(1, "Ana");

        repository.salvar(conta);

        assertTrue(repository.buscarPorId(1).isPresent());
        assertEquals(conta, repository.buscarPorId(1).orElseThrow());
    }

    @Test
    void deveRetornarOptionalVazioParaContaInexistente() {
        assertTrue(repository.buscarPorId(999).isEmpty());
    }

    @Test
    void deveRetornarOptionalVazioParaIdentificadorInvalido() {
        assertTrue(repository.buscarPorId(0).isEmpty());
        assertTrue(repository.buscarPorId(-1).isEmpty());
    }

    @Test
    void naoDeveSalvarContaNula() {
        assertThrows(IllegalArgumentException.class, () -> repository.salvar(null));
    }
}
