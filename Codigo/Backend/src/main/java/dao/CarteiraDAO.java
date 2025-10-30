package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import model.Carteira;

public class CarteiraDAO extends DAO {

    public CarteiraDAO() {
        super();
        conectar();
        criarTabelaSeNaoExistir();
    }

    public void finalize() {
        close();
    }

    private void criarTabelaSeNaoExistir() {
        try {
            String sql = "CREATE TABLE IF NOT EXISTS carteiras (" +
                         "id VARCHAR PRIMARY KEY, " +
                         "nomeConta VARCHAR(100) NOT NULL, " +
                         "saldo NUMERIC(15,2) DEFAULT 0, " +
                         "descricaoConta TEXT, " +
                         "meta NUMERIC(15,2), " +
                         "tipo VARCHAR(50), " +
                         "detalhes TEXT, " +
                         "id_icone VARCHAR(10), " +
                         "id_cor VARCHAR(10), " +
                         "id_usuario VARCHAR NOT NULL" +
                         ")";
            PreparedStatement pst = conexao.prepareStatement(sql);
            pst.executeUpdate();
            pst.close();

            String fk = "ALTER TABLE carteiras " +
                        "ADD CONSTRAINT IF NOT EXISTS fk_carteiras_usuario " +
                        "FOREIGN KEY (id_usuario) REFERENCES usuarios(id) " +
                        "ON UPDATE CASCADE ON DELETE CASCADE";
            pst = conexao.prepareStatement(fk);
            pst.executeUpdate();
            pst.close();

        } catch (SQLException e) {
            System.err.println("Erro criando/verificando tabela carteiras: " + e.getMessage());
        }
    }

    // ====== CREATE ======
    public boolean insert(Carteira carteira) {
        boolean status = false;

        // gerar id se não vier
        if (carteira.getId() == null || carteira.getId().isBlank()) {
            carteira.setId(UUID.randomUUID().toString().substring(0, 8));
        }
        // usuário demo (se vier nulo) – seu db usa VARCHAR em usuarios.id
        if (carteira.getIdUsuario() == null || carteira.getIdUsuario().isBlank()) {
            carteira.setIdUsuario("1");
        }

        String sql = "INSERT INTO carteiras (id, nomeConta, saldo, descricaoConta, meta, tipo, detalhes, id_icone, id_cor, id_usuario) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pst = conexao.prepareStatement(sql)) {
            pst.setString(1, carteira.getId());
            pst.setString(2, carteira.getNomeConta());
            pst.setDouble(3, carteira.getSaldo());
            pst.setString(4, carteira.getDescricaoConta());
            pst.setObject(5, carteira.getMeta() == 0 ? null : carteira.getMeta(), Types.NUMERIC);
            pst.setString(6, carteira.getTipo());
            pst.setString(7, carteira.getDetalhes());
            pst.setString(8, carteira.getIdIcone());
            pst.setString(9, carteira.getIdCor());
            pst.setString(10, carteira.getIdUsuario());
            pst.executeUpdate();
            status = true;
        } catch (SQLException e) {
            System.err.println("Erro ao inserir carteira: " + e.getMessage());
        }
        return status;
    }

    // ====== READ (por ID) ======
    public Carteira get(String id) {
        Carteira carteira = null;
        String sql = "SELECT * FROM carteiras WHERE id = ?";
        try (PreparedStatement pst = conexao.prepareStatement(sql)) {
            pst.setString(1, id);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                carteira = new Carteira(
                    rs.getString("id"),
                    rs.getString("nomeConta"),
                    rs.getDouble("saldo"),
                    rs.getString("descricaoConta"),
                    rs.getObject("meta") == null ? 0 : rs.getDouble("meta"),
                    rs.getString("tipo"),
                    rs.getString("detalhes"),
                    rs.getString("id_icone"),
                    rs.getString("id_cor"),
                    rs.getString("id_usuario")
                );
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar carteira: " + e.getMessage());
        }
        return carteira;
    }


    // ====== READ (todos) ======
    public List<Carteira> get() {
        return getAll("");
    }

    public List<Carteira> getOrderByNomeConta() { return getAll("nomeConta"); }
    public List<Carteira> getOrderBySaldo() { return getAll("saldo"); }
    public List<Carteira> getOrderByMeta() { return getAll("meta"); }

    private List<Carteira> getAll(String orderBy) {
        List<Carteira> carteiras = new ArrayList<>();
        String sql = "SELECT * FROM carteiras" + ((orderBy.trim().isEmpty()) ? "" : (" ORDER BY " + orderBy));
        try (Statement st = conexao.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY)) {
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                Carteira c = new Carteira(
                    rs.getString("id"),
                    rs.getString("nomeConta"),
                    rs.getDouble("saldo"),
                    rs.getString("descricaoConta"),
                    rs.getObject("meta") == null ? 0 : rs.getDouble("meta"),
                    rs.getString("tipo"),
                    rs.getString("detalhes"),
                    rs.getString("id_icone"),
                    rs.getString("id_cor"),
                    rs.getString("id_usuario")
                );
                carteiras.add(c);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar carteiras: " + e.getMessage());
        }
        return carteiras;
    }

    // ====== UPDATE ======
    public boolean update(Carteira carteira) {
        boolean status = false;
        String sql = "UPDATE carteiras SET " +
                     "nomeConta = ?, " +
                     "saldo = ?, " +
                     "descricaoConta = ?, " +
                     "meta = ?, " +
                     "tipo = ?, " +
                     "detalhes = ?, " +
                     "id_icone = ?, " +
                     "id_cor = ?, " +
                     "id_usuario = ? " +
                     "WHERE id = ?";
        try (PreparedStatement pst = conexao.prepareStatement(sql)) {
            pst.setString(1, carteira.getNomeConta());
            pst.setDouble(2, carteira.getSaldo());
            pst.setString(3, carteira.getDescricaoConta());
            pst.setObject(4, carteira.getMeta() == 0 ? null : carteira.getMeta(), Types.NUMERIC);
            pst.setString(5, carteira.getTipo());
            pst.setString(6, carteira.getDetalhes());
            pst.setString(7, carteira.getIdIcone());
            pst.setString(8, carteira.getIdCor());
            pst.setString(9, carteira.getIdUsuario());
            pst.setString(10, carteira.getId());
            pst.executeUpdate();
            status = true;
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar carteira: " + e.getMessage());
        }
        return status;
    }

    // ====== DELETE ======
    public boolean delete(String id) {
        boolean status = false;
        String sql = "DELETE FROM carteiras WHERE id = ?";
        try (PreparedStatement pst = conexao.prepareStatement(sql)) {
            pst.setString(1, id);
            pst.executeUpdate();
            status = true;
        } catch (SQLException e) {
            System.err.println("Erro ao deletar carteira: " + e.getMessage());
        }
        return status;
    }

    // ====== LISTAR POR USUÁRIO ======
    public List<Carteira> listarPorUsuario(String idUsuario) {
        List<Carteira> carteiras = new ArrayList<>();
        String sql = "SELECT * FROM carteiras WHERE id_usuario = ? ORDER BY nomeConta ASC, id ASC";
        try (PreparedStatement pst = conexao.prepareStatement(sql)) {
            pst.setString(1, idUsuario);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Carteira c = new Carteira(
                        rs.getString("id"),
                        rs.getString("nomeConta"),
                        rs.getDouble("saldo"),
                        rs.getString("descricaoConta"),
                        rs.getObject("meta") == null ? 0 : rs.getDouble("meta"),
                        rs.getString("tipo"),
                        rs.getString("detalhes"),
                        rs.getString("id_icone"),
                        rs.getString("id_cor"),
                        rs.getString("id_usuario")
                    );
                    carteiras.add(c);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro listando carteiras por usuário: " + e.getMessage());
        }
        return carteiras;
    }

    // ====== INSERIR (retorna a carteira salva) ======
    public Carteira inserir(Carteira carteira) {
        boolean ok = insert(carteira);
        if (!ok) return null;
        // retorna o registro completo do BD (com defaults etc.)
        return get(carteira.getId());
    }

    // ====== ATUALIZAR (com id no path) ======
    public boolean atualizar(String id, Carteira carteira) {
        carteira.setId(id);
        return update(carteira);
    }
}
