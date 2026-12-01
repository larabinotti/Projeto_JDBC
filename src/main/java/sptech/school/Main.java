
import sptech.school.model.*;

public static void main(String[] args) {
        Loja loja = new Loja("Doce Sabor", "Rua das Flores, 123", "(11) 99999-0000");
        loja.setId(1);

        Brigadeiro b = new Brigadeiro("Brigadeiro tradicional", 20.0, 90, 100, null,
                true, "Ao leite", false);
        Bolo bolo = new Bolo("Bolo de cenoura", 1200.0, 3600, 5, null,
                "Cenoura", "Sem recheio", 12);
        Pudim p = new Pudim("Pudim de leite", 800.0, 2400, 3, null,
                "Leite condensado", "Caramelo", 25.0);

        loja.adicionarDoce(b);
        loja.adicionarDoce(bolo);
        loja.adicionarDoce(p);

        System.out.println(loja);
        for (Doce d : loja.getDoces()) {
            System.out.println(d);
        }

        System.out.println("Cento de brigadeiro: R$ " + b.calcularPrecoCento());
        System.out.println("Preço por fatia: R$ " + bolo.calcularPrecoPorFatia());
        System.out.println("Açúcar do pudim: " + p.calcularAcucarTotal() + " g");
        System.out.println("Porções de 120 g: " + p.calcularPorcoes(120.0));
        System.out.println("Valor do estoque: R$ " + loja.calcularValorEstoque());
        System.out.println("Mais caro: " + loja.buscarMaisCaro().getNome());
    }

