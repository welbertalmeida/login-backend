package dao;

import model.Lancamento;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LancamentoDAO extends DAO {

    public LancamentoDAO() {
        super();
        conectar();
        criarTabelaSeNaoExistir();
    }

    public void criarTabelaSeNaoExistir() {
        String sql = "CREATE TABLE IF NOT EXISTS lancamentos (" +
            "id SERIAL PRIMARY KEY, " +
            "descricao TEXT NOT NULL, " +
            "valor NUMERIC(15,2) NOT NULL, " +
            "categoria VARCHAR(100), " +
            "id_carteira INTEGER NOT NULL, " +
            "recorrente BOOLEAN, " +
            "status BOOLEAN, " +
            "tipo VARCHAR(20) CHECK (tipo IN ('receita', 'despesa')), " +
            "data DATE, " +
            "CONSTRAINT fk_carteira FOREIGN KEY (id_carteira) REFERENCES carteiras(id)" +
            ")";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.executeUpdate();
            System.out.println("✅ Tabela 'lancamentos' criada/verificada com sucesso!");
        } catch (SQLException e) {
            System.err.println("Erro criando/verificando 'lancamentos': " + e.getMessage());
        }
    }

    private Lancamento fromRS(ResultSet rs) throws SQLException {
        Lancamento l = new Lancamento();
        l.setId(rs.getInt("id"));
        l.setDescricao(rs.getString("descricao"));
        l.setValor(rs.getDouble("valor"));
        l.setCategoria(rs.getString("categoria"));
        l.setIdCarteira(rs.getString("id_carteira"));
        Object recObj = rs.getObject("recorrente");
        l.setRecorrente(recObj == null ? null : rs.getBoolean("recorrente"));
        Object stObj = rs.getObject("status");
        l.setStatus(stObj == null ? null : rs.getBoolean("status"));
        l.setTipo(rs.getString("tipo"));
        Date d = rs.getDate("data");
        l.setData(d != null ? d.toString() : null);
        return l;
    }

    public List<Lancamento> listar(String tipo) {
        List<Lancamento> lista = new ArrayList<>();
        String base = "SELECT * FROM lancamentos";
        String order = " ORDER BY data DESC NULLS LAST, id DESC";
        String sql = (tipo == null || tipo.isBlank())
                ? base + order
                : base + " WHERE tipo = ? " + order;

        try (PreparedStatement ps = conexao.prepareStatement(sql)) {
            if (sql.contains(" WHERE ")) ps.setString(1, tipo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(fromRS(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erro listando lançamentos: " + e.getMessage());
        }
        return lista;
    }

    public Lancamento buscarPorId(int id) {
        String sql = "SELECT * FROM lancamentos WHERE id = ?";
        try (PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return fromRS(rs);
            }
        } catch (SQLException e) {
            System.err.println("Erro buscando lançamento: " + e.getMessage());
        }
        return null;
    }

    public Lancamento inserir(Lancamento l) {
        String sql = "INSERT INTO lancamentos (" +
             "descricao, " +
             "valor, " +
             "categoria, " +
             "id_carteira, " +
             "recorrente, " +
             "status, " +
             "tipo, " +
             "data" +
             ") VALUES (?,?,?,?,?,?,?,?) " +
             "RETURNING id";

        try (PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setString(1, l.getDescricao());
            ps.setDouble(2, l.getValor());
            ps.setString(3, l.getCategoria());
            ps.setString(4, l.getIdCarteira());
            if (l.getRecorrente() == null) ps.setNull(5, Types.BOOLEAN); else ps.setBoolean(5, l.getRecorrente());
            if (l.getStatus() == null) ps.setNull(6, Types.BOOLEAN); else ps.setBoolean(6, l.getStatus());
            ps.setString(7, l.getTipo());
            if (l.getData() == null || l.getData().isBlank()) ps.setNull(8, Types.DATE); else ps.setDate(8, Date.valueOf(l.getData()));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) l.setId(rs.getInt("id"));
            }
            return l;
        } catch (SQLException e) {
            System.err.println("Erro inserindo lançamento: " + e.getMessage());
            return null;
        }
    }

    public boolean atualizar(int id, Lancamento l) {
        String sql = "UPDATE lancamentos SET " +
             "descricao = ?, " +
             "valor = ?, " +
             "categoria = ?, " +
             "id_carteira = ?, " +
             "recorrente = ?, " +
             "status = ?, " +
             "tipo = ?, " +
             "data = ? " +
             "WHERE id = ?";

        try (PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setString(1, l.getDescricao());
            ps.setDouble(2, l.getValor());
            ps.setString(3, l.getCategoria());
            ps.setString(4, l.getIdCarteira());
            if (l.getRecorrente() == null) ps.setNull(5, Types.BOOLEAN); else ps.setBoolean(5, l.getRecorrente());
            if (l.getStatus() == null) ps.setNull(6, Types.BOOLEAN); else ps.setBoolean(6, l.getStatus());
            ps.setString(7, l.getTipo());
            if (l.getData() == null || l.getData().isBlank()) ps.setNull(8, Types.DATE); else ps.setDate(8, Date.valueOf(l.getData()));
            ps.setInt(9, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erro atualizando lançamento: " + e.getMessage());
            return false;
        }
    }

    public boolean deletar(int id) {
        String sql = "DELETE FROM lancamentos WHERE id = ?";
        try (PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erro deletando lançamento: " + e.getMessage());
            return false;
        }
    }

    public List<Lancamento> listarPorUsuario(Integer idUsuario, String tipo) {
    List<Lancamento> lista = new ArrayList<>();
    String base = "SELECT l.* " +
              "FROM lancamentos l " +
              "JOIN carteiras c ON c.id = l.id_carteira " +
              "WHERE c.id_usuario = ?";

    String filtroTipo = (tipo == null || tipo.isBlank()) ? "" : " AND l.tipo = ? ";
    String order = " ORDER BY l.data DESC NULLS LAST, l.id DESC";

    try (PreparedStatement ps = conexao.prepareStatement(base + filtroTipo + order)) {
        ps.setInt(1, idUsuario);
        if (!filtroTipo.isEmpty()) ps.setString(2, tipo);
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(fromRS(rs));
        }
    } catch (SQLException e) {
        System.err.println("Erro listando lançamentos por usuário: " + e.getMessage());
    }
    return lista;
}

}

