package sptech.school.model;

import java.util.ArrayList;
import java.util.List;

    public class Loja {

        private Integer id;
        private String nome;
        private String endereco;
        private String telefone;
        private List<Doce> doces = new ArrayList<>();

        public Loja(String nome, String endereco, String telefone) {
            this.nome = nome;
            this.endereco = endereco;
            this.telefone = telefone;
        }

        public void adicionarDoce(Doce d) {
            d.setIdLoja(this.id);
            doces.add(d);
        }


        public Double calcularValorEstoque() {
            Double total = 0.0;
            for (Doce d : doces) {
                total += d.getPreco() * d.getQuantidadeEstoque();
            }
            return total;
        }

        public Doce buscarMaisCaro() {
            Doce maisCaro = null;
            for (Doce d : doces) {
                if (maisCaro == null || d.getPreco().compareTo(maisCaro.getPreco()) > 0) {
                    maisCaro = d;
                }
            }
            return maisCaro;
        }


        public List<Doce> listarPorTipo(TipoDoce tipo) {
            List<Doce> resultado = new ArrayList<>();
            for (Doce d : doces) {
                if (d.getTipo() == tipo) {
                    resultado.add(d);
                }
            }
            return resultado;
        }


        public void aplicarPromocao(Double percentual) {
            for (Doce d : doces) {
                Double novoPreco = d.getPreco() * (1 - percentual / 100);
                d.setPreco(novoPreco);
            }
        }

        @Override
        public String toString() {
            return String.format("#%s - %s | %s | %s",
                    id == null ? "nova" : id.toString(), nome, endereco, telefone);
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

        public String getEndereco() {
            return endereco;
        }

        public void setEndereco(String endereco) {
            this.endereco = endereco;
        }

        public String getTelefone() {
            return telefone;
        }

        public void setTelefone(String telefone) {
            this.telefone = telefone;
        }

        public List<Doce> getDoces() {
            return doces;
        }

        public void setDoces(List<Doce> doces) {
            this.doces = doces;
        }
    }

