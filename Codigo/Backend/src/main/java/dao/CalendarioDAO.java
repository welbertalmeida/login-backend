package dao;

import model.Calendario;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CalendarioDAO extends DAO {
    
    public CalendarioDAO() {
        super();
        conectar();
        criarTabela();
    }

    // Criar tabela se não existir
    public void criarTabela() {
        try {
            String sql = "CREATE TABLE IF NOT EXISTS calendario (" +
                    "id SERIAL PRIMARY KEY, " +
                    "titulo VARCHAR(200) NOT NULL, " +
                    "descricao TEXT, " +
                    "data DATE NOT NULL, " +
                    "data_hora TIMESTAMP, " +
                    "tipo VARCHAR(50) NOT NULL, " +
                    "concluido BOOLEAN DEFAULT FALSE, " +
                    "cor VARCHAR(20), " +
                    "localizacao VARCHAR(200), " +
                    "data_criacao TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                    ")";
            
            PreparedStatement stmt = conexao.prepareStatement(sql);
            stmt.executeUpdate();
            stmt.close();
            
            System.out.println("✅ Tabela 'calendario' criada/verificada com sucesso!");
            
        } catch (SQLException e) {
            System.err.println("Erro ao criar tabela calendario: " + e.getMessage());
        }
    }

    // Criar evento no calendário
    public Calendario criarEvento(Calendario evento) {
    String sql = "INSERT INTO calendario (titulo, descricao, data, data_hora, tipo, concluido, cor, localizacao) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?) RETURNING id";
    
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            System.out.println("🗃️ Executando SQL: " + sql);
            
            stmt.setString(1, evento.getTitulo());
            stmt.setString(2, evento.getDescricao());
            stmt.setDate(3, Date.valueOf(evento.getData()));
            
            // Log dos valores
            System.out.println("📊 Valores: " + evento.getTitulo() + ", " + evento.getData());
            
            if (evento.getDataHora() != null) {
                stmt.setTimestamp(4, Timestamp.valueOf(evento.getDataHora()));
            } else {
                stmt.setNull(4, Types.TIMESTAMP);
            }
            
            stmt.setString(5, evento.getTipo());
            stmt.setBoolean(6, evento.isConcluido());
            stmt.setString(7, evento.getCor());
            stmt.setString(8, evento.getLocalizacao());
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                evento.setId(rs.getInt("id"));
                System.out.println("✅ Evento criado com ID: " + evento.getId());
            }
            
            return evento;
        } catch (SQLException e) {
            System.err.println("❌ Erro SQL ao criar evento: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    // Buscar evento por ID
    public Calendario buscarPorId(int id) {
        String sql = "SELECT * FROM calendario WHERE id = ?";
        
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return resultSetParaCalendario(rs);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar evento: " + e.getMessage());
        }
        return null;
    }

    // Listar todos os eventos
    public List<Calendario> listarTodos() {
        String sql = "SELECT * FROM calendario ORDER BY data, data_hora";
        List<Calendario> eventos = new ArrayList<>();
        
        try (PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                eventos.add(resultSetParaCalendario(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar eventos: " + e.getMessage());
        }
        return eventos;
    }

    // Atualizar evento
    public boolean atualizarEvento(Calendario evento) {
        String sql = "UPDATE calendario SET titulo = ?, descricao = ?, data = ?, data_hora = ?, " +
                    "tipo = ?, concluido = ?, cor = ?, localizacao = ? WHERE id = ?";
        
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setString(1, evento.getTitulo());
            stmt.setString(2, evento.getDescricao());
            stmt.setDate(3, Date.valueOf(evento.getData()));
            
            if (evento.getDataHora() != null) {
                stmt.setTimestamp(4, Timestamp.valueOf(evento.getDataHora()));
            } else {
                stmt.setNull(4, Types.TIMESTAMP);
            }
            
            stmt.setString(5, evento.getTipo());
            stmt.setBoolean(6, evento.isConcluido());
            stmt.setString(7, evento.getCor());
            stmt.setString(8, evento.getLocalizacao());
            stmt.setInt(9, evento.getId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar evento: " + e.getMessage());
        }
        return false;
    }

    // Deletar evento
    public boolean deletarEvento(int id) {
        String sql = "DELETE FROM calendario WHERE id = ?";
        
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erro ao deletar evento: " + e.getMessage());
        }
        return false;
    }

    // Buscar eventos por data
    public List<Calendario> buscarPorData(LocalDate data) {
        String sql = "SELECT * FROM calendario WHERE data = ? ORDER BY data_hora";
        List<Calendario> eventos = new ArrayList<>();
        
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(data));
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                eventos.add(resultSetParaCalendario(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar por data: " + e.getMessage());
        }
        return eventos;
    }

    // Buscar eventos por tipo
    public List<Calendario> buscarPorTipo(String tipo) {
        String sql = "SELECT * FROM calendario WHERE tipo = ? ORDER BY data, data_hora";
        List<Calendario> eventos = new ArrayList<>();
        
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setString(1, tipo);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                eventos.add(resultSetParaCalendario(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar por tipo: " + e.getMessage());
        }
        return eventos;
    }

    // Buscar eventos por título
    public List<Calendario> buscarPorTitulo(String titulo) {
        String sql = "SELECT * FROM calendario WHERE titulo ILIKE ? ORDER BY data, data_hora";
        List<Calendario> eventos = new ArrayList<>();
        
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setString(1, "%" + titulo + "%");
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                eventos.add(resultSetParaCalendario(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar por título: " + e.getMessage());
        }
        return eventos;
    }

    // Buscar eventos do mês
    public List<Calendario> buscarPorMes(int ano, int mes) {
        String sql = "SELECT * FROM calendario WHERE EXTRACT(YEAR FROM data) = ? AND EXTRACT(MONTH FROM data) = ? ORDER BY data, data_hora";
        List<Calendario> eventos = new ArrayList<>();
        
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, ano);
            stmt.setInt(2, mes);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                eventos.add(resultSetParaCalendario(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar por mês: " + e.getMessage());
        }
        return eventos;
    }

    // Marcar evento como concluído
    public boolean marcarConcluido(int id, boolean concluido) {
        String sql = "UPDATE calendario SET concluido = ? WHERE id = ?";
        
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setBoolean(1, concluido);
            stmt.setInt(2, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erro ao marcar como concluído: " + e.getMessage());
        }
        return false;
    }

    // Método auxiliar para converter ResultSet em Calendario
    private Calendario resultSetParaCalendario(ResultSet rs) throws SQLException {
        Calendario evento = new Calendario();
        evento.setId(rs.getInt("id"));
        evento.setTitulo(rs.getString("titulo"));
        evento.setDescricao(rs.getString("descricao"));
        
        // Converter Date para LocalDate
        Date data = rs.getDate("data");
        if (data != null) {
            evento.setData(data.toLocalDate());
        }
        
        // Converter Timestamp para LocalDateTime
        Timestamp dataHora = rs.getTimestamp("data_hora");
        if (dataHora != null) {
            evento.setDataHora(dataHora.toLocalDateTime());
        }
        
        evento.setTipo(rs.getString("tipo"));
        evento.setConcluido(rs.getBoolean("concluido"));
        evento.setCor(rs.getString("cor"));
        evento.setLocalizacao(rs.getString("localizacao"));
        
        return evento;
    }
}