package sptech.school.model;

public class Trufa extends Doce {

    private String recheio;
    private String cobertura;
    private Boolean alcoolica;

    public Trufa(String nome, Double pesoGramas, Integer calorias,
                 Integer quantidadeEstoque, Integer idLoja,
                 String recheio, String cobertura, Boolean alcoolica) {
        super(nome, TipoDoce.TRUFA.getPrecoBase(), pesoGramas, calorias, quantidadeEstoque, idLoja);
        this.recheio = recheio;
        this.cobertura = cobertura;
        this.alcoolica = alcoolica;
    }

    @Override
    public TipoDoce getTipo() {
        return TipoDoce.TRUFA;
    }

    /** Preço de uma caixa com N trufas; caixas a partir de 12 unidades têm 5% de desconto. */
    public Double calcularPrecoCaixa(Integer unidades) {
        if (unidades == null || unidades <= 0) {
            return 0.0;
        }
        Double total = getPreco() * unidades;
        if (unidades >= 12) {
            total = total * 0.95;
        }
        return total;
    }

    @Override
    public String exibirDetalhes() {
        return super.exibirDetalhes()
                + String.format(" | Recheio: %s | Cobertura: %s | Alcoólica: %s",
                recheio, cobertura, Boolean.TRUE.equals(alcoolica) ? "sim" : "não");
    }

    public String getRecheio() {
        return recheio;
    }

    public void setRecheio(String recheio) {
        this.recheio = recheio;
    }

    public String getCobertura() {
        return cobertura;
    }

    public void setCobertura(String cobertura) {
        this.cobertura = cobertura;
    }

    public Boolean getAlcoolica() {
        return alcoolica;
    }

    public void setAlcoolica(Boolean alcoolica) {
        this.alcoolica = alcoolica;
    }
}
