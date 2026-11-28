# Sistema Bancário
Sistema bancário via CLI em Java, com criação de contas, depósitos, saques, transferências e extrato.

## Funcionalidades
- Criar conta (o id é gerado automaticamente)
- Consultar dados da conta
- Depositar e sacar
- Transferir entre contas
- Consultar extrato com histórico de movimentações

## Tecnologias
- Java 16+ (usa `record`, `switch` com expressões lambda e pattern matching no `instanceof`)
- `BigDecimal` para todos os valores monetários
- Sem bibliotecas externas

## Como executar
```bash
javac sistema_bancario/*.java sistema_bancario/*/*.java
java sistema_bancario.Main
```

Menu do programa:
```
1 - Criar conta
2 - Consultar conta
3 - Depositar
4 - Sacar
5 - Transferir entre contas
6 - Consultar extrato
0 - Sair
```

## Exemplo de uso
```
====== BANK SYSTEM ======
1 - Criar conta
...
Escolha uma opção: 1
Nome do titular: Maria
Conta criada com sucesso!
Número da conta: 1
Titular: Maria
Saldo inicial: 0

Escolha uma opção: 3
Número da conta: 1
Valor do depósito (use ponto e até duas casas decimais): 150.50
Depósito realizado com sucesso.

Escolha uma opção: 6
Número da conta: 1

================ EXTRATO BANCÁRIO ================
Conta: 1
Data: 28/11/2026 14:32:10
Operação: DEPOSITO
Descrição: Depósito realizado
Valor: R$ 150.50
Saldo após operação: R$ 150.50
--------------------------------------------------
==================================================
```

## Estrutura do projeto
```
sistema_bancario/
├── Main.java
├── service/
│   └── BancoService.java
├── repository/
│   ├── ContaRepository.java
│   └── InMemoryContaRepository.java
└── model/
    ├── Conta.java
    ├── Transacao.java
    ├── TipoTransacao.java
    └── ValidacaoMonetaria.java
```

O que cada classe faz:
| Classe | Responsabilidade |
|---|---|
| `Main` | Menu, leitura do teclado e exibição das mensagens |
| `BancoService` | Cria contas, localiza contas pelo número e coordena as operações |
| `ContaRepository` | Interface que define como as contas são salvas e buscadas |
| `InMemoryContaRepository` | Implementação do repositório usando um `HashMap` |
| `Conta` | Guarda saldo e histórico, e aplica as regras de depósito, saque e transferência |
| `Transacao` | Registro imutável de uma movimentação (`record`) |
| `TipoTransacao` | `DEPOSITO`, `SAQUE`, `TRANSFERENCIA_ENVIADA` e `TRANSFERENCIA_RECEBIDA` |
| `ValidacaoMonetaria` | Garante que os valores tenham no máximo duas casas decimais |

## Como o sistema funciona
O projeto foi dividido em camadas. A `Main` apenas conversa com o usuário e delega tudo ao `BancoService`, que usa um `ContaRepository` para localizar as contas. As regras de cada operação ficam dentro de `Conta`.

```mermaid
flowchart LR
    U([Usuário]) --> M[Main<br/>menu de console]
    M --> S[BancoService<br/>regras de negócio]
    S --> R[(ContaRepository<br/>InMemoryContaRepository)]
    S --> C[Conta<br/>saldo + histórico]
    C --> T[Transacao<br/>registro imutável]
    C -. valida valores .-> V[ValidacaoMonetaria]
    T -. valida valores .-> V
```

### Relação entre as classes
```mermaid
classDiagram
    class Main
    class BancoService {
        -long proximoId
        +criarConta(titular) Conta
        +consultarConta(numero) Optional~Conta~
        +depositar(numero, valor)
        +sacar(numero, valor)
        +transferir(origem, destino, valor)
        +consultarHistorico(numero) List~Transacao~
    }
    class ContaRepository {
        <<interface>>
        +salvar(conta)
        +buscarPorId(id) Optional~Conta~
    }
    class InMemoryContaRepository
    class Conta {
        -long id
        -String titular
        -BigDecimal saldo
        +depositar(valor)
        +sacar(valor)
        +getHistorico() List~Transacao~
    }
    class Transacao {
        <<record>>
        LocalDateTime dataHora
        TipoTransacao tipo
        BigDecimal valor
        BigDecimal saldoAposOperacao
        String descricao
    }
    class TipoTransacao {
        <<enum>>
    }

    Main --> BancoService
    BancoService --> ContaRepository
    ContaRepository <|.. InMemoryContaRepository
    InMemoryContaRepository --> Conta
    Conta --> Transacao
    Transacao --> TipoTransacao
```

### Fluxo de uma transferência
A transferência é feita em duas etapas: primeiro os dois lançamentos são **preparados** (com todas as validações), e só depois **efetivados**. Se algo falhar no meio, a saída da conta de origem é revertida, evitando que o dinheiro "desapareça".

```mermaid
sequenceDiagram
    actor U as Usuário
    participant M as Main
    participant S as BancoService
    participant O as Conta origem
    participant D as Conta destino

    U->>M: Opção 5 (origem, destino, valor)
    M->>S: transferir(origem, destino, valor)
    S->>S: Busca as contas e verifica se são diferentes
    S->>O: prepararTransferenciaEnviada(valor)
    S->>D: prepararTransferenciaRecebida(valor)
    Note over O,D: Nenhuma conta foi alterada ainda
    S->>O: efetivarTransferencia(saída)
    S->>D: efetivarTransferencia(entrada)
    alt falha ao efetivar no destino
        S->>O: reverterTransferencia(saída)
    end
    S-->>M: sucesso ou erro
    M-->>U: mensagem na tela
```

## Regras de validação
- O valor deve ser **maior que zero** e ter **no máximo duas casas decimais**
- Saques e transferências exigem **saldo suficiente**
- Origem e destino de uma transferência devem ser **contas diferentes**
- O titular da conta não pode ser vazio
- O saldo nunca fica negativo
- Cada operação gera uma `Transacao` com data/hora, tipo, valor, descrição e saldo após a operação

## Decisões de projeto
- **`BigDecimal` em vez de `double`**: evita erros de arredondamento em valores de dinheiro.
- **`Transacao` como `record`**: depois de criada, uma movimentação não pode ser alterada, o que mantém o extrato confiável.
- **Histórico protegido**: `getHistorico()` devolve uma cópia da lista, então quem consulta não consegue modificar o extrato.
- **Repositório como interface**: o `BancoService` depende de `ContaRepository`, e não da implementação em memória. Para guardar as contas em arquivo ou banco de dados, basta criar outra implementação e passá-la no construtor.
- **Prepara antes de efetivar**: nas transferências, todas as validações acontecem antes de qualquer saldo ser alterado.
