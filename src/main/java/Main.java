import br.com.bank.model.Conta;
import br.com.bank.service.BancoService;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        BancoService bancoService = new BancoService();

        try (Scanner scanner = new Scanner(System.in)) {
            boolean executando = true;

            while (executando) {
                exibirMenu();
                System.out.print("Escolha uma opção: ");
                String opcao = scanner.nextLine().trim();

                switch (opcao) {
                    case "1" -> criarConta(scanner, bancoService);
                    case "2" -> consultarConta(scanner, bancoService);
                    case "0" -> {
                        executando = false;
                        System.out.println("Encerrando o Bank System. Até mais!");
                    }
                    default -> System.out.println("Opção inválida. Tente novamente.");
                }
            }
        }
    }

    private static void exibirMenu() {
        System.out.println();
        System.out.println("====== BANK SYSTEM ======");
        System.out.println("1 - Criar conta");
        System.out.println("2 - Consultar conta");
        System.out.println("0 - Sair");
        System.out.println("=========================");
    }

    private static void criarConta(Scanner scanner, BancoService bancoService) {
        System.out.print("Nome do titular: ");
        String titular = scanner.nextLine();

        try {
            Conta conta = bancoService.criarConta(titular);
            System.out.println("Conta criada com sucesso!");
            System.out.println("Número da conta: " + conta.getNumero());
            System.out.println("Titular: " + conta.getTitular());
            System.out.println("Saldo inicial: " + conta.getSaldo());
        } catch (IllegalArgumentException exception) {
            System.out.println("Não foi possível criar a conta: " + exception.getMessage());
        }
    }

    private static void consultarConta(Scanner scanner, BancoService bancoService) {
        System.out.print("Número da conta: ");
        String entrada = scanner.nextLine().trim();

        try {
            long numero = Long.parseLong(entrada);
            Conta conta = bancoService.consultarConta(numero);

            if (conta == null) {
                System.out.println("Conta não encontrada.");
                return;
            }

            System.out.println();
            System.out.println("====== DADOS DA CONTA ======");
            System.out.println("Número: " + conta.getNumero());
            System.out.println("Titular: " + conta.getTitular());
            System.out.println("Saldo: " + conta.getSaldo());
            System.out.println("============================");
        } catch (NumberFormatException exception) {
            System.out.println("Número da conta inválido. Informe um número inteiro.");
        }
    }
}
