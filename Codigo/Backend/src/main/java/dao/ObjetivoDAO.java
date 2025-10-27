package dao;

import model.Objetivo;
import model.Deposito;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ObjetivoDAO extends DAO {
    
    // ID do usuário fixo para demonstração - em produção, isso viria da autenticação
    private static final int ID_USUARIO_DEMO = 1;
    
    public ObjetivoDAO() {
        super();
        conectar();
    }

    // Atualizar a criação da tabela para incluir id_usuario
    public void criarTabelas() {
        try {
            // Tabela de objetivos atualizada
            String sqlObjetivos = "CREATE TABLE IF NOT EXISTS objetivos (" +
                    "id SERIAL PRIMARY KEY, " +
                    "nome VARCHAR(100) NOT NULL, " +
                    "valor NUMERIC(15,2), " +
                    "valorInicial NUMERIC(15,2), " +
                    "data DATE, " +
                    "cor VARCHAR(10), " +
                    "descricao TEXT, " +
                    "icone VARCHAR(100), " +
                    "id_usuario INTEGER NOT NULL" + // Adicionado NOT NULL
                    ")";
            
            // Tabela de depósitos permanece a mesma
            String sqlDepositos = "CREATE TABLE IF NOT EXISTS depositos (" +
                    "id BIGINT PRIMARY KEY, " +
                    "valor NUMERIC(15,2) NOT NULL, " +
                    "data DATE, " +
                    "id_objetivo INT REFERENCES objetivos(id)" +
                    ")";
            
            PreparedStatement stmt = conexao.prepareStatement(sqlObjetivos);
            stmt.executeUpdate();
            stmt.close();
            
            stmt = conexao.prepareStatement(sqlDepositos);
            stmt.executeUpdate();
            stmt.close();
            
            System.out.println("✅ Tabelas criadas/verificadas com sucesso!");
            
        } catch (SQLException e) {
            System.err.println("Erro ao criar tabelas: " + e.getMessage());
        }
    }

    // Buscar todos os objetivos do usuário
    public List<Objetivo> findAll() {
        List<Objetivo> objetivos = new ArrayList<>();
        
        try {
            String sql = "SELECT id, nome, valor, valorInicial, data, cor, descricao, icone, id_usuario " +
                        "FROM objetivos " +
                        "WHERE id_usuario = ? " + // Filtro por usuário
                        "ORDER BY id DESC";
            
            PreparedStatement stmt = conexao.prepareStatement(sql);
            stmt.setInt(1, ID_USUARIO_DEMO);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Objetivo objetivo = criarObjetivoFromResultSet(rs);
                objetivos.add(objetivo);
            }
            
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Erro ao buscar objetivos: " + e.getMessage());
        }
        
        return objetivos;
    }

    // Buscar objetivos não concluídos do usuário
    public List<Objetivo> findNaoConcluidos() {
        List<Objetivo> objetivos = new ArrayList<>();
        
        try {
            String sql = "SELECT id, nome, valor, valorInicial, data, cor, descricao, icone, id_usuario " +
                        "FROM objetivos " +
                        "WHERE id_usuario = ? " + // Filtro por usuário
                        "ORDER BY id DESC";
            
            PreparedStatement stmt = conexao.prepareStatement(sql);
            stmt.setInt(1, ID_USUARIO_DEMO);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Objetivo objetivo = criarObjetivoFromResultSet(rs);
                objetivos.add(objetivo);
            }
            
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Erro ao buscar objetivos não concluídos: " + e.getMessage());
        }
        
        return objetivos;
    }

    // Buscar objetivo por ID (com verificação de usuário)
    public Objetivo findById(int id) {
        Objetivo objetivo = null;
        
        try {
            String sql = "SELECT id, nome, valor, valorInicial, data, cor, descricao, icone, id_usuario " +
                        "FROM objetivos " +
                        "WHERE id = ? AND id_usuario = ?"; // Verifica usuário
            
            PreparedStatement stmt = conexao.prepareStatement(sql);
            stmt.setInt(1, id);
            stmt.setInt(2, ID_USUARIO_DEMO);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                objetivo = criarObjetivoFromResultSet(rs);
            }
            
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Erro ao buscar objetivo: " + e.getMessage());
        }
        
        return objetivo;
    }

    // Salvar novo objetivo com id_usuario
    public Objetivo save(Objetivo objetivo) {
        try {
            String sql = "INSERT INTO objetivos (nome, valor, valorInicial, data, cor, descricao, icone, id_usuario) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?) " + // Adicionado id_usuario
                        "RETURNING id";
            
            PreparedStatement stmt = conexao.prepareStatement(sql);
            stmt.setString(1, objetivo.getNome());
            stmt.setDouble(2, objetivo.getValor());
            stmt.setDouble(3, objetivo.getValorInicial());
            
            if (objetivo.getData() != null && !objetivo.getData().isEmpty()) {
                Date sqlDate = Date.valueOf(objetivo.getData());
                stmt.setDate(4, sqlDate);
            } else {
                stmt.setNull(4, Types.DATE);
            }
            
            stmt.setString(5, objetivo.getCor());
            stmt.setString(6, objetivo.getDescricao());
            stmt.setString(7, objetivo.getIcone());
            stmt.setInt(8, ID_USUARIO_DEMO); // Define o id_usuario
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                objetivo.setId(rs.getInt("id"));
            }
            
            stmt.close();
            return objetivo;
            
        } catch (SQLException e) {
            System.err.println("Erro ao salvar objetivo: " + e.getMessage());
            return null;
        }
    }

    // Atualizar objetivo existente (com verificação de usuário)
    public boolean update(Objetivo objetivo) {
        try {
            String sql = "UPDATE objetivos " +
                        "SET nome = ?, valor = ?, valorInicial = ?, data = ?, cor = ?, " +
                        "descricao = ?, icone = ? " +
                        "WHERE id = ? AND id_usuario = ?"; // Verifica usuário
            
            PreparedStatement stmt = conexao.prepareStatement(sql);
            stmt.setString(1, objetivo.getNome());
            stmt.setDouble(2, objetivo.getValor());
            stmt.setDouble(3, objetivo.getValorInicial());
            
            if (objetivo.getData() != null && !objetivo.getData().isEmpty()) {
                Date sqlDate = Date.valueOf(objetivo.getData());
                stmt.setDate(4, sqlDate);
            } else {
                stmt.setNull(4, Types.DATE);
            }
            
            stmt.setString(5, objetivo.getCor());
            stmt.setString(6, objetivo.getDescricao());
            stmt.setString(7, objetivo.getIcone());
            stmt.setInt(8, objetivo.getId());
            stmt.setInt(9, ID_USUARIO_DEMO); // Verifica usuário
            
            int rowsAffected = stmt.executeUpdate();
            stmt.close();
            
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar objetivo: " + e.getMessage());
            return false;
        }
    }

    // Deletar objetivo (com verificação de usuário)
    public boolean delete(int id) {
        try {
            // Primeiro deletar os depósitos associados
            String sqlDepositos = "DELETE FROM depositos WHERE id_objetivo = ? " +
                                "AND id_objetivo IN (SELECT id FROM objetivos WHERE id_usuario = ?)";
            PreparedStatement stmt = conexao.prepareStatement(sqlDepositos);
            stmt.setInt(1, id);
            stmt.setInt(2, ID_USUARIO_DEMO);
            stmt.executeUpdate();
            stmt.close();
            
            // Depois deletar o objetivo (com verificação de usuário)
            String sql = "DELETE FROM objetivos WHERE id = ? AND id_usuario = ?";
            stmt = conexao.prepareStatement(sql);
            stmt.setInt(1, id);
            stmt.setInt(2, ID_USUARIO_DEMO);
            
            int rowsAffected = stmt.executeUpdate();
            stmt.close();
            
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Erro ao deletar objetivo: " + e.getMessage());
            return false;
        }
    }

    // Método auxiliar para criar objeto Objetivo a partir do ResultSet
    private Objetivo criarObjetivoFromResultSet(ResultSet rs) throws SQLException {
        Objetivo objetivo = new Objetivo();
        objetivo.setId(rs.getInt("id"));
        objetivo.setNome(rs.getString("nome"));
        objetivo.setValor(rs.getDouble("valor"));
        objetivo.setValorInicial(rs.getDouble("valorInicial"));
        
        Date sqlDate = rs.getDate("data");
        if (sqlDate != null) {
            objetivo.setData(sqlDate.toString());
        }
        
        objetivo.setCor(rs.getString("cor"));
        objetivo.setDescricao(rs.getString("descricao"));
        objetivo.setIcone(rs.getString("icone"));
        
        // Carregar depósitos
        objetivo.setDepositos(findDepositosByObjetivoId(objetivo.getId()));
        
        return objetivo;
    }

    // Métodos para depósitos (permanecem os mesmos)
    private List<Deposito> findDepositosByObjetivoId(int objetivoId) {
        List<Deposito> depositos = new ArrayList<>();
        
        try {
            String sql = "SELECT id, valor, data, id_objetivo " +
                        "FROM depositos " +
                        "WHERE id_objetivo = ? " +
                        "ORDER BY id DESC";
            
            PreparedStatement stmt = conexao.prepareStatement(sql);
            stmt.setInt(1, objetivoId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Deposito deposito = new Deposito();
                deposito.setId(rs.getInt("id"));
                deposito.setValor(rs.getDouble("valor"));
                
                Date sqlDate = rs.getDate("data");
                if (sqlDate != null) {
                    deposito.setData(sqlDate.toString());
                }
                
                deposito.setObjetivoId(rs.getInt("id_objetivo"));
                depositos.add(deposito);
            }
            
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Erro ao buscar depósitos: " + e.getMessage());
        }
        
        return depositos;
    }

    // Adicionar depósito a um objetivo
    public boolean adicionarDeposito(Deposito deposito) {
        try {
            // Verificar se o objetivo pertence ao usuário
            String sqlVerifica = "SELECT id FROM objetivos WHERE id = ? AND id_usuario = ?";
            PreparedStatement stmtVerifica = conexao.prepareStatement(sqlVerifica);
            stmtVerifica.setInt(1, deposito.getObjetivoId());
            stmtVerifica.setInt(2, ID_USUARIO_DEMO);
            ResultSet rs = stmtVerifica.executeQuery();
            
            if (!rs.next()) {
                stmtVerifica.close();
                return false; // Objetivo não pertence ao usuário
            }
            stmtVerifica.close();
            
            // Inserir depósito
            String sqlDeposito = "INSERT INTO depositos (id, valor, data, id_objetivo) " +
                                "VALUES (?, ?, ?, ?)";
            
            PreparedStatement stmt = conexao.prepareStatement(sqlDeposito);
            stmt.setLong(1, System.currentTimeMillis());
            stmt.setDouble(2, deposito.getValor());
            
            if (deposito.getData() != null && !deposito.getData().isEmpty()) {
                Date sqlDate = Date.valueOf(deposito.getData());
                stmt.setDate(3, sqlDate);
            } else {
                stmt.setNull(3, Types.DATE);
            }
            
            stmt.setInt(4, deposito.getObjetivoId());
            stmt.executeUpdate();
            stmt.close();
            
            // Atualizar valor inicial do objetivo
            String sqlUpdate = "UPDATE objetivos " +
                             "SET valorInicial = valorInicial + ? " +
                             "WHERE id = ? AND id_usuario = ?";
            
            stmt = conexao.prepareStatement(sqlUpdate);
            stmt.setDouble(1, deposito.getValor());
            stmt.setInt(2, deposito.getObjetivoId());
            stmt.setInt(3, ID_USUARIO_DEMO);
            stmt.executeUpdate();
            stmt.close();
            
            return true;
            
        } catch (SQLException e) {
            System.err.println("Erro ao adicionar depósito: " + e.getMessage());
            return false;
        }
    }
}