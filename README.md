# Loja de Doces - Projeto JDBC

Sistema de cadastro de lojas de doces desenvolvido em Java, com persistência em banco de dados MySQL usando JDBC. O projeto explora herança, classes abstratas e sobrescrita de métodos, levando a hierarquia de classes do Java para a estrutura do banco de dados.

> Atividade Exploratória (Individual) - 22/10/2026

---

## Sobre o projeto

O sistema permite cadastrar lojas e os doces que cada uma vende. Todo doce tem informações em comum (nome, preço, peso, calorias, estoque), e cada tipo de doce tem também características e comportamentos próprios:

| Tipo       | Atributos próprios                          | Método exclusivo                        |
|------------|---------------------------------------------|-----------------------------------------|
| Brigadeiro | granulado, tipo de chocolate, gourmet       | `calcularPrecoCento()`                  |
| Bolo       | sabor da massa, recheio, número de fatias   | `calcularPrecoPorFatia()`               |
| Pudim      | sabor, tipo de calda, percentual de açúcar  | `calcularAcucarTotal()`, `calcularPorcoes()` |
| Trufa      | recheio, cobertura, alcoólica               | `calcularPrecoCaixa()`                  |

## Funcionalidades

- Cadastro de lojas
- Cadastro de doces (brigadeiro, bolo, pudim e trufa) vinculados a uma loja
- Listagem de lojas e de doces
- Listagem dos doces de uma loja específica
- Busca de doces por nome
- Filtro de doces por tipo
- Relatório da loja: valor total em estoque, doce mais caro e os cálculos de cada tipo de doce
- Aplicação de promoção (desconto percentual) em todos os doces de uma loja

## Diagrama de classes

```mermaid
classDiagram
    direction TB

    class Loja {
        -Integer id
        -String nome
        -String endereco
        -String telefone
        -List~Doce~ doces
        +adicionarDoce(Doce d) void
        +calcularValorEstoque() Double
        +buscarMaisCaro() Doce
        +listarPorTipo(TipoDoce tipo) List~Doce~
        +aplicarPromocao(Double percentual) void
    }

    class Doce {
        <<abstract>>
        -Integer id
        -String nome
        -Double preco
        -Double pesoGramas
        -Integer calorias
        -Integer quantidadeEstoque
        -Integer idLoja
        +getTipo() TipoDoce*
        +exibirDetalhes() String
    }

    class TipoDoce {
        <<enumeration>>
        BRIGADEIRO
        BOLO
        PUDIM
        TRUFA
        -String descricao
        -Double precoBase
    }

    class Brigadeiro {
        -Boolean granulado
        -String tipoChocolate
        -Boolean gourmet
        +getTipo() TipoDoce
        +calcularPrecoCento() Double
        +exibirDetalhes() String
    }

    class Bolo {
        -String saborMassa
        -String recheio
        -Integer numeroFatias
        +getTipo() TipoDoce
        +calcularPrecoPorFatia() Double
        +exibirDetalhes() String
    }

    class Pudim {
        -String sabor
        -String tipoCalda
        -Double percentualAcucar
        +getTipo() TipoDoce
        +calcularAcucarTotal() Double
        +calcularPorcoes(Double gramasPorcao) Integer
        +exibirDetalhes() String
    }

    class Trufa {
        -String recheio
        -String cobertura
        -Boolean alcoolica
        +getTipo() TipoDoce
        +calcularPrecoCaixa(Integer unidades) Double
        +exibirDetalhes() String
    }

    class BancoDados {
        -String url
        -String usuario
        -String senha
        +conectar() Connection
        +cadastrarLoja(Loja loja) void
        +listarLojas() List~Loja~
        +buscarLoja(Integer idLoja) Loja
        +cadastrarDoce(Doce doce) void
        +listarDoces() List~Doce~
        +listarDocesDaLoja(Integer idLoja) List~Doce~
        +buscarDocesPorNome(String termo) List~Doce~
        +listarDocesPorTipo(TipoDoce tipo) List~Doce~
        +aplicarPromocao(Integer idLoja, Double percentual) int
    }

    class Menu {
        -BancoDados banco
        -Scanner scanner
        +iniciar() void
    }

    Doce <|-- Brigadeiro
    Doce <|-- Bolo
    Doce <|-- Pudim
    Doce <|-- Trufa
    Loja "1" o-- "0..*" Doce : vende
    Doce ..> TipoDoce
    Menu --> BancoDados
    BancoDados ..> Loja
    BancoDados ..> Doce
```

### Responsabilidade de cada classe

- **Loja**: representa uma loja e concentra as operações sobre o conjunto de doces dela.
- **Doce**: classe abstrata com os atributos comuns a todos os doces. Define o método abstrato `getTipo()`.
- **Brigadeiro, Bolo, Pudim e Trufa**: subclasses de `Doce`, cada uma com atributos e métodos próprios.
- **TipoDoce**: enum com a descrição e o preço base de cada tipo de doce.
- **BancoDados**: abre a conexão com o MySQL e executa todos os comandos SQL via JDBC.
- **Menu**: interface de linha de comando. Recebe as opções e chama os métodos de `BancoDados`.

## Banco de dados

A herança foi mapeada no modelo **tabela por subclasse**: a tabela `doce` guarda os atributos comuns e cada subclasse tem sua própria tabela (`brigadeiro`, `bolo`, `pudim`, `trufa`) com os atributos exclusivos, usando o mesmo `id_doce` como chave primária e estrangeira.

```
loja (1) ──< doce (N) ──┬── brigadeiro
                        ├── bolo
                        ├── pudim
                        └── trufa
```

O cadastro de um doce grava as duas tabelas dentro de uma transação, e a listagem junta tudo com `LEFT JOIN` para montar o objeto da subclasse certa.

O script está em [`banco/script-lojadedoces.sql`](banco/script-lojadedoces.sql) e já inclui dados de exemplo.

## Como executar

**Requisitos:** Java 25, Maven e MySQL 8+.

1. Crie o banco rodando o script:
   ```bash
   mysql -u root -p < banco/script-lojadedoces.sql
   ```
2. Configure o acesso ao banco. Por padrão o sistema usa `jdbc:mysql://localhost:3306/loja_doces`, usuário `root` e senha vazia. Para usar outros valores, defina as variáveis de ambiente:
   ```bash
   export DB_URL=jdbc:mysql://localhost:3306/loja_doces
   export DB_USER=root
   export DB_PASSWORD=sua_senha
   ```
   No IntelliJ, elas podem ser definidas em *Run > Edit Configurations > Environment variables*.
3. Execute a classe `sptech.school.Main` pelo IntelliJ ou pelo terminal:
   ```bash
   mvn compile exec:java -Dexec.mainClass=sptech.school.Main
   ```

## Estrutura

```
banco/
  script-lojadedoces.sql
src/main/java/sptech/school/
  Main.java
  banco/BancoDados.java
  menu/Menu.java
  model/
    Loja.java, Doce.java, TipoDoce.java
    Brigadeiro.java, Bolo.java, Pudim.java, Trufa.java
```
