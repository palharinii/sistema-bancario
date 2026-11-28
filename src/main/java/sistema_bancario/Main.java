package sistema_bancario;

import sistema_bancario.model.Conta;
import sistema_bancario.model.Transacao;
import sistema_bancario.service.BancoService;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {
    private static void consultarExtrato(Scanner scanner, BancoService bancoService) {
        System.out.print("Número da conta: ");
        String entradaNumero = scanner.nextLine().strip();

        try {
            long numero = Long.parseLong(entradaNumero);
            List<Transacao> historico = bancoService.consultarHistorico(numero);
            DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

            System.out.println();

            System.out.println("================ EXTRATO BANCÁRIO ================");
            System.out.println("Conta: " + numero);

            if(historico.isEmpty()) {
                System.out.println("Nenhuma movimentação registrada.");
            } else {
                for(Transacao transacao : historico) {
                    System.out.println("Data: " + transacao.dataHora().format(formato));
                    System.out.println("Operação: " + transacao.tipo());
                    System.out.println("Descrição: " + transacao.descricao());
                    System.out.println("Valor: R$ " + transacao.valor());
                    System.out.println("Saldo após operação: R$ " + transacao.saldoAposOperacao());
                    System.out.println("--------------------------------------------------");
                }
            }

            System.out.println("==================================================");
        } catch(NumberFormatException exception) {
            System.out.println("Número da conta inválido. Informe um número inteiro.");
        } catch(IllegalArgumentException exception) {
            System.out.println("Não foi possível consultar o extrato: " + exception.getMessage());
        }
    }

    private static void transferir(Scanner scanner, BancoService bancoService) {
        System.out.print("Número da conta de origem: ");
        String entradaOrigem = scanner.nextLine().strip();

        System.out.print("Número da conta de destino: ");
        String entradaDestino = scanner.nextLine().strip();

        System.out.print("Valor da transferência (use ponto e até duas casas decimais): ");
        String entradaValor = scanner.nextLine().strip();

        try {
            long numeroOrigem = Long.parseLong(entradaOrigem);
            long numeroDestino = Long.parseLong(entradaDestino);
            BigDecimal valor = new BigDecimal(entradaValor);

            bancoService.transferir(numeroOrigem, numeroDestino, valor);
            System.out.println("Transferência realizada com sucesso.");

        } catch(NumberFormatException exception) {
            System.out.println("Entrada inválida. Informe números de conta inteiros e um valor válido.");
        } catch(IllegalArgumentException | IllegalStateException exception) {
            System.out.println("Não foi possível realizar a transferência: " + exception.getMessage());
        }
    }

    private static void sacar(Scanner scanner, BancoService bancoService) {
        System.out.print("Número da conta: ");
        String entradaNumero = scanner.nextLine().strip();

        System.out.print("Valor do saque (use ponto e até duas casas decimais): ");
        String entradaValor = scanner.nextLine().strip();

        try {
            long numero = Long.parseLong(entradaNumero);
            BigDecimal valor = new BigDecimal(entradaValor);

            bancoService.sacar(numero, valor);
            System.out.println("Saque realizado com sucesso.");

        } catch(NumberFormatException exception) {
            System.out.println("Entrada inválida. Informe um número de conta inteiro e um valor válido.");
        } catch(IllegalArgumentException | IllegalStateException exception) {
            System.out.println("Não foi possível realizar o saque: " + exception.getMessage());
        }
    }

    private static void depositar(Scanner scanner, BancoService bancoService) {
        System.out.print("Número da conta: ");
        String entradaNumero = scanner.nextLine().strip();

        System.out.print("Valor do depósito (use ponto e até duas casas decimais): ");
        String entradaValor = scanner.nextLine().strip();
        try {
            long numero = Long.parseLong(entradaNumero);
            BigDecimal valor = new BigDecimal(entradaValor);

            bancoService.depositar(numero, valor);
            System.out.println("Depósito realizado com sucesso.");

        } catch(NumberFormatException exception) {
            System.out.println("Entrada inválida. Informe um número de conta inteiro e um valor válido.");
        } catch(IllegalArgumentException | IllegalStateException exception) {
            System.out.println("Não foi possível realizar o depósito: " + exception.getMessage());
        }
    }

    private static void consultarConta(Scanner scanner, BancoService bancoService) {
        System.out.print("Número da conta: ");
        String entrada = scanner.nextLine().strip();

        try {
            long numero = Long.parseLong(entrada);
            Optional<Conta> resultado = bancoService.consultarConta(numero);

            if(resultado.isEmpty()) {
                System.out.println("Conta não encontrada.");
                return;
            }

            Conta conta = resultado.get();

            System.out.println();
            System.out.println("====== DADOS DA CONTA ======");
            System.out.println("Número: " + conta.getId());
            System.out.println("Titular: " + conta.getTitular());
            System.out.println("Saldo: " + conta.getSaldo());
            System.out.println("============================");

        } catch(NumberFormatException exception) {
            System.out.println("Número da conta inválido. Informe um número inteiro.");
        }
    }

    private static void criarConta(Scanner scanner, BancoService bancoService) {
        System.out.print("Nome do titular: ");
        String titular = scanner.nextLine();

        try {
            Conta conta = bancoService.criarConta(titular);

            System.out.println("Conta criada com sucesso!");
            System.out.println("Número da conta: " + conta.getId());
            System.out.println("Titular: " + conta.getTitular());
            System.out.println("Saldo inicial: " + conta.getSaldo());

        } catch(IllegalArgumentException exception) {
            System.out.println("Não foi possível criar a conta: " + exception.getMessage());
        }
    }

    private static void exibirMenu() {
        System.out.println();
        System.out.println("====== SISTEMA BANCÁRIO ======");
        System.out.println("1 - Criar conta");
        System.out.println("2 - Consultar conta");
        System.out.println("3 - Depositar");
        System.out.println("4 - Sacar");
        System.out.println("5 - Transferir entre contas");
        System.out.println("6 - Consultar extrato");
        System.out.println("0 - Sair");
        System.out.println("=========================");
    }

    public static void main(String[] args) {
        BancoService bancoService = new BancoService();

        try(Scanner scanner = new Scanner(System.in)) {
            boolean executando = true;

            while(executando) {
                exibirMenu();

                System.out.print("Escolha uma opção: ");
                String opcao = scanner.nextLine().strip();

                switch(opcao) {
                    case "1" -> criarConta(scanner, bancoService);
                    case "2" -> consultarConta(scanner, bancoService);
                    case "3" -> depositar(scanner, bancoService);
                    case "4" -> sacar(scanner, bancoService);
                    case "5" -> transferir(scanner, bancoService);
                    case "6" -> consultarExtrato(scanner, bancoService);
                    case "0" -> {
                        executando = false;
                        System.out.println("Encerrando o sistema... Até mais!");
                    }

                    default -> System.out.println("Opção inválida. Tente novamente.");
                }
            }
        }
    }
}