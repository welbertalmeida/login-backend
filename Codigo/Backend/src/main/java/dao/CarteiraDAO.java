/*package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Carteira;

public class CarteiraDAO extends DAO {

    public CarteiraDAO() {
        super();
        conectar();
    }

    public void finalize() {
        close();
    }

    // ====== CREATE ======
    public boolean insert(Carteira carteira) {
        boolean status = false;
        String sql = "INSERT INTO carteiras (id, nomeConta, saldo, descricaoConta, meta, tipo, detalhes, id_icone, id_cor) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pst = conexao.prepareStatement(sql)) {
            pst.setString(1, carteira.getId());
            pst.setString(2, carteira.getNomeConta());
            pst.setDouble(3, carteira.getSaldo());
            pst.setString(4, carteira.getDescricaoConta());
            pst.setDouble(5, carteira.getMeta());
            pst.setString(6, carteira.getTipo());
            pst.setString(7, carteira.getDetalhes());
            pst.setString(8, carteira.getIdIcone());
            pst.setString(9, carteira.getIdCor());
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
                    rs.getDouble("meta"),
                    rs.getString("tipo"),
                    rs.getString("detalhes"),
                    rs.getString("id_icone"),
                    rs.getString("id_cor")
                );
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar carteira: " + e.getMessage());
        }
        return carteira;
    }

    // ====== READ (todos) ======
    public List<Carteira> get() {
        return get("");
    }

    public List<Carteira> getOrderByNomeConta() {
        return get("nomeConta");
    }

    public List<Carteira> getOrderBySaldo() {
        return get("saldo");
    }

    public List<Carteira> getOrderByMeta() {
        return get("meta");
    }

    private List<Carteira> get(String orderBy) {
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
                    rs.getDouble("meta"),
                    rs.getString("tipo"),
                    rs.getString("detalhes"),
                    rs.getString("id_icone"),
                    rs.getString("id_cor")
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
        String sql = "UPDATE carteiras SET nomeConta = ?, saldo = ?, descricaoConta = ?, meta = ?, tipo = ?, detalhes = ?, id_icone = ?, id_cor = ? WHERE id = ?";
        try (PreparedStatement pst = conexao.prepareStatement(sql)) {
            pst.setString(1, carteira.getNomeConta());
            pst.setDouble(2, carteira.getSaldo());
            pst.setString(3, carteira.getDescricaoConta());
            pst.setDouble(4, carteira.getMeta());
            pst.setString(5, carteira.getTipo());
            pst.setString(6, carteira.getDetalhes());
            pst.setString(7, carteira.getIdIcone());
            pst.setString(8, carteira.getIdCor());
            pst.setString(9, carteira.getId());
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
}
    */
