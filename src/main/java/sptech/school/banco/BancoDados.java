package sptech.school.banco;

import sptech.school.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Responsável por abrir a conexão com o MySQL e executar todo o SQL do sistema.
 *
 * A configuração pode ser feita por variáveis de ambiente:
 * DB_URL, DB_USER e DB_PASSWORD. Se não existirem, usa os valores padrão abaixo.
 */
public class BancoDados {

    private static final String URL_PADRAO = "jdbc:mysql://localhost:3306/loja_doces";
    private static final String USUARIO_PADRAO = "root";
    private static final String SENHA_PADRAO = "";

    /**
     * Consulta base: junta a tabela doce com as tabelas de cada subclasse.
     * Só uma das subclasses terá valores em cada linha (as outras vêm NULL).
     */
    private static final String SELECT_DOCES = """
            SELECT d.id_doce, d.nome, d.preco, d.peso_gramas, d.calorias,
                   d.quantidade_estoque, d.tipo, d.id_loja,
                   b.granulado, b.tipo_chocolate, b.gourmet,
                   bo.sabor_massa, bo.recheio, bo.numero_fatias,
                   p.sabor, p.tipo_calda, p.percentual_acucar,
                   t.recheio AS trufa_recheio, t.cobertura, t.alcoolica
              FROM doce d
              LEFT JOIN brigadeiro b ON b.id_doce = d.id_doce
              LEFT JOIN bolo bo      ON bo.id_doce = d.id_doce
              LEFT JOIN pudim p      ON p.id_doce = d.id_doce
              LEFT JOIN trufa t      ON t.id_doce = d.id_doce
            """;

    private final String url;
    private final String usuario;
    private final String senha;

    public BancoDados() {
        this.url = valorOuPadrao(System.getenv("DB_URL"), URL_PADRAO);
        this.usuario = valorOuPadrao(System.getenv("DB_USER"), USUARIO_PADRAO);
        this.senha = valorOuPadrao(System.getenv("DB_PASSWORD"), SENHA_PADRAO);
    }

    public BancoDados(String url, String usuario, String senha) {
        this.url = url;
        this.usuario = usuario;
        this.senha = senha;
    }

    private static String valorOuPadrao(String valor, String padrao) {
        return valor == null || valor.isBlank() ? padrao : valor;
    }

    public Connection conectar() throws SQLException {
        return DriverManager.getConnection(url, usuario, senha);
    }

    // ===================== LOJA =====================

    public void cadastrarLoja(Loja loja) throws SQLException {
        String sql = "INSERT INTO loja (nome, endereco, telefone) VALUES (?, ?, ?)";
        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, loja.getNome());
            ps.setString(2, loja.getEndereco());
            ps.setString(3, loja.getTelefone());
            ps.executeUpdate();

            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    loja.setId(chaves.getInt(1));
                }
            }
        }
    }

    public List<Loja> listarLojas() throws SQLException {
        String sql = "SELECT id, nome, endereco, telefone FROM loja ORDER BY id";
        List<Loja> lojas = new ArrayList<>();
        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lojas.add(mapearLoja(rs));
            }
        }
        return lojas;
    }

    /** Busca a loja pelo id já com a lista de doces preenchida (ou null se não existir). */
    public Loja buscarLoja(Integer idLoja) throws SQLException {
        String sql = "SELECT id, nome, endereco, telefone FROM loja WHERE id = ?";
        Loja loja = null;
        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idLoja);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    loja = mapearLoja(rs);
                }
            }
        }
        if (loja != null) {
            loja.setDoces(listarDocesDaLoja(idLoja));
        }
        return loja;
    }

    private Loja mapearLoja(ResultSet rs) throws SQLException {
        Loja loja = new Loja(rs.getString("nome"), rs.getString("endereco"), rs.getString("telefone"));
        loja.setId(rs.getInt("id"));
        return loja;
    }

    // ===================== DOCE =====================

    /**
     * Insere o doce em duas etapas, dentro de uma transação:
     * 1) os atributos comuns na tabela doce;
     * 2) os atributos próprios na tabela da subclasse, usando o mesmo id.
     */
    public void cadastrarDoce(Doce doce) throws SQLException {
        String sqlDoce = """
                INSERT INTO doce (nome, preco, peso_gramas, calorias, quantidade_estoque, tipo, id_loja)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = conectar()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sqlDoce, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, doce.getNome());
                    ps.setDouble(2, doce.getPreco());
                    ps.setDouble(3, doce.getPesoGramas());
                    ps.setInt(4, doce.getCalorias());
                    ps.setInt(5, doce.getQuantidadeEstoque());
                    ps.setString(6, doce.getTipo().name());
                    ps.setInt(7, doce.getIdLoja());
                    ps.executeUpdate();

                    try (ResultSet chaves = ps.getGeneratedKeys()) {
                        if (chaves.next()) {
                            doce.setId(chaves.getInt(1));
                        }
                    }
                }

                inserirSubclasse(conn, doce);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private void inserirSubclasse(Connection conn, Doce doce) throws SQLException {
        if (doce instanceof Brigadeiro b) {
            String sql = "INSERT INTO brigadeiro (id_doce, granulado, tipo_chocolate, gourmet) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, b.getId());
                ps.setBoolean(2, b.getGranulado());
                ps.setString(3, b.getTipoChocolate());
                ps.setBoolean(4, b.getGourmet());
                ps.executeUpdate();
            }
        } else if (doce instanceof Bolo bo) {
            String sql = "INSERT INTO bolo (id_doce, sabor_massa, recheio, numero_fatias) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, bo.getId());
                ps.setString(2, bo.getSaborMassa());
                ps.setString(3, bo.getRecheio());
                ps.setInt(4, bo.getNumeroFatias());
                ps.executeUpdate();
            }
        } else if (doce instanceof Pudim p) {
            String sql = "INSERT INTO pudim (id_doce, sabor, tipo_calda, percentual_acucar) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, p.getId());
                ps.setString(2, p.getSabor());
                ps.setString(3, p.getTipoCalda());
                ps.setDouble(4, p.getPercentualAcucar());
                ps.executeUpdate();
            }
        } else if (doce instanceof Trufa t) {
            String sql = "INSERT INTO trufa (id_doce, recheio, cobertura, alcoolica) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, t.getId());
                ps.setString(2, t.getRecheio());
                ps.setString(3, t.getCobertura());
                ps.setBoolean(4, t.getAlcoolica());
                ps.executeUpdate();
            }
        }
    }

    public List<Doce> listarDoces() throws SQLException {
        return consultarDoces(SELECT_DOCES + " ORDER BY d.id_doce");
    }

    public List<Doce> listarDocesDaLoja(Integer idLoja) throws SQLException {
        return consultarDoces(SELECT_DOCES + " WHERE d.id_loja = ? ORDER BY d.id_doce", idLoja);
    }

    public List<Doce> buscarDocesPorNome(String termo) throws SQLException {
        return consultarDoces(SELECT_DOCES + " WHERE d.nome LIKE ? ORDER BY d.nome", "%" + termo + "%");
    }

    public List<Doce> listarDocesPorTipo(TipoDoce tipo) throws SQLException {
        return consultarDoces(SELECT_DOCES + " WHERE d.tipo = ? ORDER BY d.id_doce", tipo.name());
    }

    /** Aplica um desconto percentual em todos os doces de uma loja. Retorna quantos doces foram alterados. */
    public int aplicarPromocao(Integer idLoja, Double percentual) throws SQLException {
        String sql = "UPDATE doce SET preco = ROUND(preco * (1 - ? / 100), 2) WHERE id_loja = ?";
        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, percentual);
            ps.setInt(2, idLoja);
            return ps.executeUpdate();
        }
    }

    private List<Doce> consultarDoces(String sql, Object... parametros) throws SQLException {
        List<Doce> doces = new ArrayList<>();
        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setObject(i + 1, parametros[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    doces.add(mapearDoce(rs));
                }
            }
        }
        return doces;
    }

    /** Transforma uma linha do SELECT_DOCES no objeto da subclasse correta. */
    private Doce mapearDoce(ResultSet rs) throws SQLException {
        String nome = rs.getString("nome");
        Double peso = rs.getDouble("peso_gramas");
        Integer calorias = rs.getInt("calorias");
        Integer estoque = rs.getInt("quantidade_estoque");
        Integer idLoja = rs.getInt("id_loja");
        TipoDoce tipo = TipoDoce.valueOf(rs.getString("tipo"));

        Doce doce = switch (tipo) {
            case BRIGADEIRO -> new Brigadeiro(nome, peso, calorias, estoque, idLoja,
                    rs.getBoolean("granulado"), rs.getString("tipo_chocolate"), rs.getBoolean("gourmet"));
            case BOLO -> new Bolo(nome, peso, calorias, estoque, idLoja,
                    rs.getString("sabor_massa"), rs.getString("recheio"), rs.getInt("numero_fatias"));
            case PUDIM -> new Pudim(nome, peso, calorias, estoque, idLoja,
                    rs.getString("sabor"), rs.getString("tipo_calda"), rs.getDouble("percentual_acucar"));
            case TRUFA -> new Trufa(nome, peso, calorias, estoque, idLoja,
                    rs.getString("trufa_recheio"), rs.getString("cobertura"), rs.getBoolean("alcoolica"));
        };

        // o construtor usa o preço base do tipo; aqui vale o preço gravado no banco
        doce.setId(rs.getInt("id_doce"));
        doce.setPreco(rs.getDouble("preco"));
        return doce;
    }
}
