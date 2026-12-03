package sptech.school.model;

public class Pudim extends Doce {

    private String sabor;
    private String tipoCalda;
    private Double percentualAcucar;

    public Pudim(String nome, Double pesoGramas, Integer calorias,
                 Integer quantidadeEstoque, Integer idLoja,
                 String sabor, String tipoCalda, Double percentualAcucar) {
        super(nome, TipoDoce.PUDIM.getPrecoBase(), pesoGramas, calorias, quantidadeEstoque, idLoja);
        this.sabor = sabor;
        this.tipoCalda = tipoCalda;
        this.percentualAcucar = percentualAcucar;
    }

    @Override
    public TipoDoce getTipo() {
        return TipoDoce.PUDIM;
    }

    public Double calcularAcucarTotal() {
        return getPesoGramas() * percentualAcucar / 100;
    }


    public Integer calcularPorcoes(Double gramasPorcao) {
        if (gramasPorcao == null || gramasPorcao <= 0) {
            return 0;
        }
        Double porcoes = getPesoGramas() / gramasPorcao;
        return porcoes.intValue();
    }

    @Override
    public String exibirDetalhes() {
        return super.exibirDetalhes()
                + String.format(" | Sabor: %s | Calda: %s | Açúcar: %.1f%%",
                sabor, tipoCalda, percentualAcucar);
    }

    public String getSabor() {
        return sabor;
    }

    public void setSabor(String sabor) {
        this.sabor = sabor;
    }

    public String getTipoCalda() {
        return tipoCalda;
    }

    public void setTipoCalda(String tipoCalda) {
        this.tipoCalda = tipoCalda;
    }

    public Double getPercentualAcucar() {
        return percentualAcucar;
    }

    public void setPercentualAcucar(Double percentualAcucar) {
        this.percentualAcucar = percentualAcucar;
    }
}