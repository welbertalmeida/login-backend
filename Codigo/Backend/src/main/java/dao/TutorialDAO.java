package dao;

import model.Tutorial;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TutorialDAO extends DAO {
    
    public TutorialDAO() {
        super();
        conectar();
    }

    // Criar tabela se não existir
    public void criarTabela() {
        try {
            String sql = "CREATE TABLE IF NOT EXISTS tutoriais (" +
                    "id SERIAL PRIMARY KEY, " +
                    "url VARCHAR(500), " +
                    "titulo VARCHAR(200) NOT NULL, " +
                    "descricao TEXT, " +
                    "youtubeId VARCHAR(50), " +
                    "duracao INTEGER DEFAULT 0, " +
                    "data_criacao TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                    ")";
            
            PreparedStatement stmt = conexao.prepareStatement(sql);
            stmt.executeUpdate();
            stmt.close();
            
            System.out.println("✅ Tabela 'tutoriais' criada/verificada com sucesso!");
            
        } catch (SQLException e) {
            System.err.println("Erro ao criar tabela tutoriais: " + e.getMessage());
        }
    }

    // Criar tutorial
    public Tutorial criarTutorial(Tutorial tutorial) {
        String sql = "INSERT INTO tutoriais (url, titulo, descricao, youtubeId, duracao) VALUES (?, ?, ?, ?, ?) RETURNING id";
        
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setString(1, tutorial.getUrl());
            stmt.setString(2, tutorial.getTitulo());
            stmt.setString(3, tutorial.getDescricao());
            stmt.setString(4, tutorial.getYoutubeId());
            stmt.setInt(5, tutorial.getDuracao());
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                tutorial.setId(rs.getInt("id"));
            }
            
            return tutorial;
        } catch (SQLException e) {
            System.err.println("Erro ao criar tutorial: " + e.getMessage());
            return null;
        }
    }

    // Buscar tutorial por ID
    public Tutorial buscarPorId(int id) {
        String sql = "SELECT * FROM tutoriais WHERE id = ?";
        
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return resultSetParaTutorial(rs);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar tutorial: " + e.getMessage());
        }
        return null;
    }

    // Listar todos os tutoriais
    public List<Tutorial> listarTodos() {
        String sql = "SELECT * FROM tutoriais ORDER BY data_criacao DESC";
        List<Tutorial> tutoriais = new ArrayList<>();
        
        try (PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                tutoriais.add(resultSetParaTutorial(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar tutoriais: " + e.getMessage());
        }
        return tutoriais;
    }

    // Atualizar tutorial
    public boolean atualizarTutorial(Tutorial tutorial) {
        String sql = "UPDATE tutoriais SET url = ?, titulo = ?, descricao = ?, youtubeId = ?, duracao = ? WHERE id = ?";
        
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setString(1, tutorial.getUrl());
            stmt.setString(2, tutorial.getTitulo());
            stmt.setString(3, tutorial.getDescricao());
            stmt.setString(4, tutorial.getYoutubeId());
            stmt.setInt(5, tutorial.getDuracao());
            stmt.setInt(6, tutorial.getId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar tutorial: " + e.getMessage());
        }
        return false;
    }

    // Deletar tutorial
    public boolean deletarTutorial(int id) {
        String sql = "DELETE FROM tutoriais WHERE id = ?";
        
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erro ao deletar tutorial: " + e.getMessage());
        }
        return false;
    }

    // Buscar por título
    public List<Tutorial> buscarPorTitulo(String titulo) {
        String sql = "SELECT * FROM tutoriais WHERE titulo ILIKE ? ORDER BY titulo";
        List<Tutorial> tutoriais = new ArrayList<>();
        
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setString(1, "%" + titulo + "%");
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                tutoriais.add(resultSetParaTutorial(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar por título: " + e.getMessage());
        }
        return tutoriais;
    }

    // Método auxiliar para converter ResultSet em Tutorial (CORRIGIDO)
    private Tutorial resultSetParaTutorial(ResultSet rs) throws SQLException {
        Tutorial tutorial = new Tutorial();
        tutorial.setId(rs.getInt("id"));
        tutorial.setUrl(rs.getString("url"));
        tutorial.setTitulo(rs.getString("titulo"));
        tutorial.setDescricao(rs.getString("descricao"));
        tutorial.setYoutubeId(rs.getString("youtubeId"));
        tutorial.setDuracao(rs.getInt("duracao"));
        
        // Converter Timestamp para String - CORREÇÃO AQUI
        Timestamp timestamp = rs.getTimestamp("data_criacao");
        if (timestamp != null) {
            // Converter para String no formato ISO
            tutorial.setDataCriacao(timestamp.toLocalDateTime().toString());
        }
        
        return tutorial;
    }
}