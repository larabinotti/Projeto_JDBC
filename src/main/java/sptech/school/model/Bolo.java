package sptech.school.model;

public class Bolo extends Doce {

    private String saborMassa;
    private String recheio;
    private Integer numeroFatias;

    public Bolo(String nome, Double pesoGramas, Integer calorias,
                Integer quantidadeEstoque, Integer idLoja,
                String saborMassa, String recheio, Integer numeroFatias) {
        super(nome, TipoDoce.BOLO.getPrecoBase(), pesoGramas, calorias, quantidadeEstoque, idLoja);
        this.saborMassa = saborMassa;
        this.recheio = recheio;
        this.numeroFatias = numeroFatias;
    }

    @Override
    public TipoDoce getTipo() {
        return TipoDoce.BOLO;
    }

    public Double calcularPrecoPorFatia() {
        if (numeroFatias == null || numeroFatias <= 0) {
            return 0.0;
        }
        return getPreco() / numeroFatias;
    }

    @Override
    public String exibirDetalhes() {
        return super.exibirDetalhes()
                + String.format(" | Massa: %s | Recheio: %s | Fatias: %d",
                saborMassa, recheio, numeroFatias);
    }

    public String getSaborMassa() {
        return saborMassa;
    }

    public void setSaborMassa(String saborMassa) {
        this.saborMassa = saborMassa;
    }

    public String getRecheio() {
        return recheio;
    }

    public void setRecheio(String recheio) {
        this.recheio = recheio;
    }

    public Integer getNumeroFatias() {
        return numeroFatias;
    }

    public void setNumeroFatias(Integer numeroFatias) {
        this.numeroFatias = numeroFatias;
    }
}

