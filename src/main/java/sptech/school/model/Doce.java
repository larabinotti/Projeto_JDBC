package sptech.school.model;

public abstract class Doce {

    private Integer id;
    private String nome;
    private Double preco;
    private Double pesoGramas;
    private Integer calorias;
    private Integer quantidadeEstoque;
    private Integer idLoja;

    public Doce(String nome, Double preco, Double pesoGramas, Integer calorias,
                Integer quantidadeEstoque, Integer idLoja) {
        this.nome = nome;
        this.preco = preco;
        this.pesoGramas = pesoGramas;
        this.calorias = calorias;
        this.quantidadeEstoque = quantidadeEstoque;
        this.idLoja = idLoja;
    }

    public abstract TipoDoce getTipo();

    public String exibirDetalhes() {
        return String.format("[%s] #%d - %s | R$ %.2f | %.0fg | %d kcal | Estoque: %d",
                getTipo().getDescricao(), id, nome, preco, pesoGramas, calorias, quantidadeEstoque);
    }

    @Override
    public String toString() {
        return exibirDetalhes();
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Double getPreco() {
        return preco;
    }

    public void setPreco(Double preco) {
        this.preco = preco;
    }

    public Double getPesoGramas() {
        return pesoGramas;
    }

    public void setPesoGramas(Double pesoGramas) {
        this.pesoGramas = pesoGramas;
    }

    public Integer getCalorias() {
        return calorias;
    }

    public void setCalorias(Integer calorias) {
        this.calorias = calorias;
    }

    public Integer getQuantidadeEstoque() {
        return quantidadeEstoque;
    }

    public void setQuantidadeEstoque(Integer quantidadeEstoque) {
        this.quantidadeEstoque = quantidadeEstoque;
    }

    public Integer getIdLoja() {
        return idLoja;
    }

    public void setIdLoja(Integer idLoja) {
        this.idLoja = idLoja;
    }
}