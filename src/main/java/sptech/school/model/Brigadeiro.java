package sptech.school.model;

public class Brigadeiro extends Doce {

    private Boolean granulado ;
    private String tipoChocolate;
    private Boolean gourmet;

    public Brigadeiro(String nome, Double pesoGramas, Integer calorias,Integer quantidadeEstoque, Integer idLoja,Boolean granulado, String tipoChocolate, Boolean gourmet) {
        super(nome, TipoDoce.BRIGADEIRO.getPrecoBase(), pesoGramas, calorias, quantidadeEstoque, idLoja);
        this.granulado = granulado;
        this.tipoChocolate = tipoChocolate;
        this.gourmet = gourmet;
    }

    @Override
    public TipoDoce getTipo() {
        return TipoDoce.BRIGADEIRO;
    }

    public Double calcularPrecoCento() {
        Double total = getTipo().getPrecoBase() * 100;
        if (gourmet.equals(Boolean.TRUE)) {
            total = total * 0.90;
        }
        return total;
    }

    @Override
    public String exibirDetalhes() {
        return super.exibirDetalhes()
                + String.format(" | Granulado: %s | Chocolate: %s | Gourmet: %s",
                Boolean.TRUE.equals(granulado) ? "sim" : "não",
                tipoChocolate,
                Boolean.TRUE.equals(gourmet) ? "sim" : "não");
    }

    public Boolean getGranulado() {
        return granulado;
    }

    public void setGranulado(Boolean granulado) {
        this.granulado= granulado;
    }

    public String getTipoChocolate() {
        return tipoChocolate;
    }

    public void setTipoChocolate(String tipoChocolate) {
        this.tipoChocolate = tipoChocolate;
    }

    public Boolean getGourmet() {
        return gourmet;
    }

    public void setGourmet(Boolean gourmet) {
        this.gourmet = gourmet;
    }
}