package sptech.school.model;

public enum TipoDoce {

    BRIGADEIRO("Brigadeiro", 2.50),
    BOLO("Bolo", 45.00),
    PUDIM("Pudim", 38.00),
    TRUFA("Trufa", 4.00);

    private final String descricao;
    private final Double precoBase;

    TipoDoce(String descricao, Double precoBase) {
        this.descricao = descricao;
        this.precoBase = precoBase;
    }

    public String getDescricao() {
        return descricao;
    }

    public Double getPrecoBase() {
        return precoBase;
    }
}
