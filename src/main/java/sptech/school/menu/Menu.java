package sptech.school.menu;

import sptech.school.banco.BancoDados;
import sptech.school.model.*;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/** Interface de linha de comando. Toda leitura/gravação passa pelo BancoDados. */
public class Menu {

    private final BancoDados banco;
    private final Scanner scanner = new Scanner(System.in);

    public Menu(BancoDados banco) {
        this.banco = banco;
    }

    public void iniciar() {
        int opcao;
        do {
            exibirOpcoes();
            opcao = lerInteiro("Escolha uma opção: ");
            try {
                executar(opcao);
            } catch (SQLException e) {
                System.out.println("Erro no banco de dados: " + e.getMessage());
            }
        } while (opcao != 0);
    }

    private void exibirOpcoes() {
        System.out.println("""

                ====== LOJA DE DOCES ======
                 1 - Cadastrar loja
                 2 - Listar lojas
                 3 - Cadastrar doce
                 4 - Listar todos os doces
                 5 - Listar doces de uma loja
                 6 - Buscar doce por nome
                 7 - Filtrar doces por tipo
                 8 - Relatório de uma loja
                 9 - Aplicar promoção em uma loja
                 0 - Sair
                ===========================""");
    }

    private void executar(int opcao) throws SQLException {
        switch (opcao) {
            case 1 -> cadastrarLoja();
            case 2 -> listarLojas();
            case 3 -> cadastrarDoce();
            case 4 -> imprimirDoces(banco.listarDoces());
            case 5 -> listarDocesDaLoja();
            case 6 -> buscarPorNome();
            case 7 -> filtrarPorTipo();
            case 8 -> relatorioLoja();
            case 9 -> aplicarPromocao();
            case 0 -> System.out.println("Até mais!");
            default -> System.out.println("Opção inválida.");
        }
    }

    // ===================== AÇÕES =====================

    private void cadastrarLoja() throws SQLException {
        String nome = lerTexto("Nome: ");
        String endereco = lerTexto("Endereço: ");
        String telefone = lerTexto("Telefone: ");

        Loja loja = new Loja(nome, endereco, telefone);
        banco.cadastrarLoja(loja);
        System.out.println("Loja cadastrada: " + loja);
    }

    private void listarLojas() throws SQLException {
        List<Loja> lojas = banco.listarLojas();
        if (lojas.isEmpty()) {
            System.out.println("Nenhuma loja cadastrada.");
            return;
        }
        lojas.forEach(System.out::println);
    }

    private void cadastrarDoce() throws SQLException {
        Loja loja = escolherLoja();
        if (loja == null) {
            return;
        }
        TipoDoce tipo = escolherTipo();

        String nome = lerTexto("Nome do doce: ");
        Double peso = lerDecimal("Peso (g): ");
        Integer calorias = lerInteiro("Calorias (kcal): ");
        Integer estoque = lerInteiro("Quantidade em estoque: ");

        Doce doce = switch (tipo) {
            case BRIGADEIRO -> new Brigadeiro(nome, peso, calorias, estoque, loja.getId(),
                    lerSimNao("Tem granulado? (s/n): "),
                    lerTexto("Tipo de chocolate: "),
                    lerSimNao("É gourmet? (s/n): "));
            case BOLO -> new Bolo(nome, peso, calorias, estoque, loja.getId(),
                    lerTexto("Sabor da massa: "),
                    lerTexto("Recheio: "),
                    lerInteiro("Número de fatias: "));
            case PUDIM -> new Pudim(nome, peso, calorias, estoque, loja.getId(),
                    lerTexto("Sabor: "),
                    lerTexto("Tipo de calda: "),
                    lerDecimal("Percentual de açúcar (%): "));
            case TRUFA -> new Trufa(nome, peso, calorias, estoque, loja.getId(),
                    lerTexto("Recheio: "),
                    lerTexto("Cobertura: "),
                    lerSimNao("É alcoólica? (s/n): "));
        };

        System.out.printf("Preço base de %s: R$ %.2f%n", tipo.getDescricao(), tipo.getPrecoBase());
        if (lerSimNao("Deseja informar outro preço? (s/n): ")) {
            doce.setPreco(lerDecimal("Preço (R$): "));
        }

        banco.cadastrarDoce(doce);
        System.out.println("Doce cadastrado: " + doce);
    }

    private void listarDocesDaLoja() throws SQLException {
        Loja loja = escolherLoja();
        if (loja != null) {
            System.out.println(loja);
            imprimirDoces(loja.getDoces());
        }
    }

    private void buscarPorNome() throws SQLException {
        String termo = lerTexto("Digite parte do nome: ");
        imprimirDoces(banco.buscarDocesPorNome(termo));
    }

    private void filtrarPorTipo() throws SQLException {
        TipoDoce tipo = escolherTipo();
        imprimirDoces(banco.listarDocesPorTipo(tipo));
    }

    /** Usa os métodos da própria Loja e das subclasses sobre os dados vindos do banco. */
    private void relatorioLoja() throws SQLException {
        Loja loja = escolherLoja();
        if (loja == null) {
            return;
        }
        System.out.println(loja);
        imprimirDoces(loja.getDoces());
        if (loja.getDoces().isEmpty()) {
            return;
        }

        System.out.printf("Valor total do estoque: R$ %.2f%n", loja.calcularValorEstoque());
        System.out.println("Doce mais caro: " + loja.buscarMaisCaro().getNome());

        for (Doce d : loja.getDoces()) {
            if (d instanceof Brigadeiro b) {
                System.out.printf("- %s: cento por R$ %.2f%n", b.getNome(), b.calcularPrecoCento());
            } else if (d instanceof Bolo bo) {
                System.out.printf("- %s: R$ %.2f por fatia%n", bo.getNome(), bo.calcularPrecoPorFatia());
            } else if (d instanceof Pudim p) {
                System.out.printf("- %s: %.1f g de açúcar, %d porções de 120 g%n",
                        p.getNome(), p.calcularAcucarTotal(), p.calcularPorcoes(120.0));
            } else if (d instanceof Trufa t) {
                System.out.printf("- %s: caixa com 12 por R$ %.2f%n", t.getNome(), t.calcularPrecoCaixa(12));
            }
        }
    }

    private void aplicarPromocao() throws SQLException {
        Loja loja = escolherLoja();
        if (loja == null) {
            return;
        }
        Double percentual = lerDecimal("Percentual de desconto (%): ");
        if (percentual <= 0 || percentual >= 100) {
            System.out.println("O desconto deve estar entre 0 e 100.");
            return;
        }
        int alterados = banco.aplicarPromocao(loja.getId(), percentual);
        System.out.println(alterados + " doce(s) com desconto aplicado.");
    }

    // ===================== AUXILIARES =====================

    private Loja escolherLoja() throws SQLException {
        List<Loja> lojas = banco.listarLojas();
        if (lojas.isEmpty()) {
            System.out.println("Cadastre uma loja primeiro.");
            return null;
        }
        lojas.forEach(System.out::println);
        Loja loja = banco.buscarLoja(lerInteiro("Id da loja: "));
        if (loja == null) {
            System.out.println("Loja não encontrada.");
        }
        return loja;
    }

    private TipoDoce escolherTipo() {
        TipoDoce[] tipos = TipoDoce.values();
        for (int i = 0; i < tipos.length; i++) {
            System.out.printf("%d - %s%n", i + 1, tipos[i].getDescricao());
        }
        while (true) {
            int escolha = lerInteiro("Tipo: ");
            if (escolha >= 1 && escolha <= tipos.length) {
                return tipos[escolha - 1];
            }
            System.out.println("Tipo inválido.");
        }
    }

    private void imprimirDoces(List<Doce> doces) {
        if (doces.isEmpty()) {
            System.out.println("Nenhum doce encontrado.");
            return;
        }
        doces.forEach(System.out::println);
    }

    private String lerTexto(String mensagem) {
        System.out.print(mensagem);
        return scanner.nextLine().trim();
    }

    private Integer lerInteiro(String mensagem) {
        while (true) {
            try {
                return Integer.parseInt(lerTexto(mensagem));
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro.");
            }
        }
    }

    private Double lerDecimal(String mensagem) {
        while (true) {
            try {
                return Double.parseDouble(lerTexto(mensagem).replace(",", "."));
            } catch (NumberFormatException e) {
                System.out.println("Digite um número (ex.: 12,50).");
            }
        }
    }

    private Boolean lerSimNao(String mensagem) {
        while (true) {
            String resposta = lerTexto(mensagem).toLowerCase();
            if (resposta.startsWith("s")) {
                return true;
            }
            if (resposta.startsWith("n")) {
                return false;
            }
            System.out.println("Responda s ou n.");
        }
    }
}
