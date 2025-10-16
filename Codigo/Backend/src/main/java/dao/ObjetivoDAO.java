package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Objetivo;

public class ObjetivoDAO extends DAO {

    public ObjetivoDAO() {
        super();
        conectar();
    }

    public void finalize() {
        close();
    }

    // ====== CREATE ======
    public boolean insert(Objetivo objetivo) {
        boolean status = false;
        String sql = "INSERT INTO objetivos (nome, valor, valorInicial, data, cor, descricao, icone) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pst = conexao.prepareStatement(sql)) {
            pst.setString(1, objetivo.getNome());
            pst.setDouble(2, objetivo.getValor());
            pst.setDouble(3, objetivo.getValorInicial());
            pst.setString(4, objetivo.getData());
            pst.setString(5, objetivo.getCor());
            pst.setString(6, objetivo.getDescricao());
            pst.setString(7, objetivo.getIcone());
            pst.executeUpdate();
            status = true;
        } catch (SQLException e) {
            System.err.println("Erro ao inserir objetivo: " + e.getMessage());
        }
        return status;
    }

    // ====== READ (por ID) ======
    public Objetivo get(int id) {
        Objetivo objetivo = null;
        String sql = "SELECT * FROM objetivos WHERE id = ?";
        try (PreparedStatement pst = conexao.prepareStatement(sql)) {
            pst.setInt(1, id);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                objetivo = new Objetivo(
                    rs.getInt("id"),
                    rs.getString("nome"),
                    rs.getDouble("valor"),
                    rs.getDouble("valorInicial"),
                    rs.getString("data"),
                    rs.getString("cor"),
                    rs.getString("descricao"),
                    rs.getString("icone")
                );
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar objetivo: " + e.getMessage());
        }
        return objetivo;
    }

    // ====== READ (todos) ======
    public List<Objetivo> get() {
        return get("");
    }

    public List<Objetivo> getOrderByNome() {
        return get("nome");
    }

    public List<Objetivo> getOrderByValor() {
        return get("valor");
    }

    public List<Objetivo> getOrderByData() {
        return get("data");
    }

    private List<Objetivo> get(String orderBy) {
        List<Objetivo> objetivos = new ArrayList<>();
        String sql = "SELECT * FROM objetivos" + ((orderBy.trim().isEmpty()) ? "" : (" ORDER BY " + orderBy));
        try (Statement st = conexao.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY)) {
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                Objetivo obj = new Objetivo(
                    rs.getInt("id"),
                    rs.getString("nome"),
                    rs.getDouble("valor"),
                    rs.getDouble("valorInicial"),
                    rs.getString("data"),
                    rs.getString("cor"),
                    rs.getString("descricao"),
                    rs.getString("icone")
                );
                objetivos.add(obj);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar objetivos: " + e.getMessage());
        }
        return objetivos;
    }

    // ====== UPDATE ======
    public boolean update(Objetivo objetivo) {
        boolean status = false;
        String sql = "UPDATE objetivos SET nome = ?, valor = ?, valorInicial = ?, data = ?, cor = ?, descricao = ?, icone = ? WHERE id = ?";
        try (PreparedStatement pst = conexao.prepareStatement(sql)) {
            pst.setString(1, objetivo.getNome());
            pst.setDouble(2, objetivo.getValor());
            pst.setDouble(3, objetivo.getValorInicial());
            pst.setString(4, objetivo.getData());
            pst.setString(5, objetivo.getCor());
            pst.setString(6, objetivo.getDescricao());
            pst.setString(7, objetivo.getIcone());
            pst.setInt(8, objetivo.getId());
            pst.executeUpdate();
            status = true;
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar objetivo: " + e.getMessage());
        }
        return status;
    }

    // ====== DELETE ======
    public boolean delete(int id) {
        boolean status = false;
        String sql = "DELETE FROM objetivos WHERE id = ?";
        try (PreparedStatement pst = conexao.prepareStatement(sql)) {
            pst.setInt(1, id);
            pst.executeUpdate();
            status = true;
        } catch (SQLException e) {
            System.err.println("Erro ao deletar objetivo: " + e.getMessage());
        }
        return status;
    }
}
