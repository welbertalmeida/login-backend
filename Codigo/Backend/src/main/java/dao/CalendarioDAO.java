package dao;

import model.Calendario;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CalendarioDAO extends DAO {
    
    public CalendarioDAO() {
        super();
    }

    // Criar evento - VERSÃO CORRIGIDA
    public boolean criarEvento(Calendario evento) {
        boolean status = false;
        try {
            if (conectar()) {
                // USANDO OS NOMES EXATOS DAS COLUNAS DO BANCO
                String sql = "INSERT INTO calendario (titulo, descricao, data, data_hora, tipo, concluido, " +
                           "cor, localizacao, prioridade, notificar, data_notificacao, repeticao, data_fim, " +
                           "usuario_id, data_criacao, data_atualizacao) " +
                           "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
                
                System.out.println("Executando SQL: " + sql);
                
                PreparedStatement ps = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                
                // Preencher os parâmetros
                ps.setString(1, evento.getTitulo());
                ps.setString(2, evento.getDescricao() != null ? evento.getDescricao() : "");
                ps.setDate(3, Date.valueOf(evento.getData()));
                ps.setTimestamp(4, evento.getDataHora() != null ? Timestamp.valueOf(evento.getDataHora()) : null);
                ps.setString(5, evento.getTipo() != null ? evento.getTipo() : "evento");
                ps.setBoolean(6, evento.isConcluido()); // CORRIGIDO: concluido
                ps.setString(7, evento.getCor() != null ? evento.getCor() : "");
                ps.setString(8, evento.getLocalizacao() != null ? evento.getLocalizacao() : "");
                ps.setString(9, evento.getPrioridade() != null ? evento.getPrioridade() : "media");
                ps.setBoolean(10, evento.isNotificar());
                ps.setTimestamp(11, evento.getDataNotificacao() != null ? Timestamp.valueOf(evento.getDataNotificacao()) : null);
                ps.setString(12, evento.getRepeticao() != null ? evento.getRepeticao() : "");
                ps.setDate(13, evento.getDataFim() != null ? Date.valueOf(evento.getDataFim()) : null);
                ps.setInt(14, evento.getUsuarioId());
                ps.setTimestamp(15, Timestamp.valueOf(java.time.LocalDateTime.now()));
                ps.setTimestamp(16, Timestamp.valueOf(java.time.LocalDateTime.now()));
                
                System.out.println("Parâmetros definidos, executando insert...");
                int affectedRows = ps.executeUpdate();
                
                if (affectedRows > 0) {
                    try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                        if (generatedKeys.next()) {
                            evento.setId(generatedKeys.getInt(1));
                            System.out.println("Evento criado com ID: " + evento.getId());
                        }
                    }
                    status = true;
                }
                
                ps.close();
                close();
            }
        } catch (SQLException e) {
            System.err.println("Erro SQL ao criar evento: " + e.getMessage());
            System.err.println("SQL State: " + e.getSQLState());
            System.err.println("Error Code: " + e.getErrorCode());
            e.printStackTrace();
        }
        return status;
    }

    // Buscar todos os eventos - CORRIGIDO
    public List<Calendario> listarEventos() {
        List<Calendario> eventos = new ArrayList<>();
        try {
            if (conectar()) {
                String sql = "SELECT * FROM calendario ORDER BY data, data_hora";
                PreparedStatement ps = conexao.prepareStatement(sql);
                ResultSet rs = ps.executeQuery();
                
                while (rs.next()) {
                    Calendario evento = mapearEvento(rs);
                    eventos.add(evento);
                }
                rs.close();
                ps.close();
                close();
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar eventos: " + e.getMessage());
        }
        return eventos;
    }

    // Buscar eventos por mês/ano - CORRIGIDO
    public List<Calendario> listarEventosPorMes(int ano, int mes) {
        List<Calendario> eventos = new ArrayList<>();
        try {
            if (conectar()) {
                String sql = "SELECT * FROM calendario WHERE EXTRACT(YEAR FROM data) = ? AND EXTRACT(MONTH FROM data) = ? ORDER BY data, data_hora";
                PreparedStatement ps = conexao.prepareStatement(sql);
                ps.setInt(1, ano);
                ps.setInt(2, mes);
                ResultSet rs = ps.executeQuery();
                
                while (rs.next()) {
                    Calendario evento = mapearEvento(rs);
                    eventos.add(evento);
                }
                rs.close();
                ps.close();
                close();
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar eventos por mês: " + e.getMessage());
        }
        return eventos;
    }

    // Buscar evento por ID - CORRIGIDO
    public Calendario buscarEvento(int id) {
        Calendario evento = null;
        try {
            if (conectar()) {
                String sql = "SELECT * FROM calendario WHERE id = ?";
                PreparedStatement ps = conexao.prepareStatement(sql);
                ps.setInt(1, id);
                ResultSet rs = ps.executeQuery();
                
                if (rs.next()) {
                    evento = mapearEvento(rs);
                }
                rs.close();
                ps.close();
                close();
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar evento: " + e.getMessage());
        }
        return evento;
    }

    // Atualizar evento - CORRIGIDO
    public boolean atualizarEvento(Calendario evento) {
        boolean status = false;
        try {
            if (conectar()) {
                String sql = "UPDATE calendario SET titulo = ?, descricao = ?, data = ?, data_hora = ?, " +
                           "tipo = ?, concluido = ?, cor = ?, localizacao = ?, prioridade = ?, notificar = ?, " +
                           "data_notificacao = ?, repeticao = ?, data_fim = ?, usuario_id = ?, " +
                           "data_atualizacao = ? WHERE id = ?";
                PreparedStatement ps = conexao.prepareStatement(sql);
                ps.setString(1, evento.getTitulo());
                ps.setString(2, evento.getDescricao());
                ps.setDate(3, Date.valueOf(evento.getData()));
                ps.setTimestamp(4, evento.getDataHora() != null ? Timestamp.valueOf(evento.getDataHora()) : null);
                ps.setString(5, evento.getTipo());
                ps.setBoolean(6, evento.isConcluido()); // CORRIGIDO: concluido
                ps.setString(7, evento.getCor());
                ps.setString(8, evento.getLocalizacao());
                ps.setString(9, evento.getPrioridade());
                ps.setBoolean(10, evento.isNotificar());
                ps.setTimestamp(11, evento.getDataNotificacao() != null ? Timestamp.valueOf(evento.getDataNotificacao()) : null);
                ps.setString(12, evento.getRepeticao());
                ps.setDate(13, evento.getDataFim() != null ? Date.valueOf(evento.getDataFim()) : null);
                ps.setInt(14, evento.getUsuarioId());
                ps.setTimestamp(15, Timestamp.valueOf(java.time.LocalDateTime.now()));
                ps.setInt(16, evento.getId());
                
                ps.executeUpdate();
                ps.close();
                close();
                status = true;
            }
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar evento: " + e.getMessage());
        }
        return status;
    }

    // Excluir evento
    public boolean excluirEvento(int id) {
        boolean status = false;
        try {
            if (conectar()) {
                String sql = "DELETE FROM calendario WHERE id = ?";
                PreparedStatement ps = conexao.prepareStatement(sql);
                ps.setInt(1, id);
                
                ps.executeUpdate();
                ps.close();
                close();
                status = true;
            }
        } catch (SQLException e) {
            System.err.println("Erro ao excluir evento: " + e.getMessage());
        }
        return status;
    }

    // Marcar como concluído - CORRIGIDO
    public boolean marcarConcluido(int id) {
        boolean status = false;
        try {
            if (conectar()) {
                String sql = "UPDATE calendario SET concluido = true, data_atualizacao = ? WHERE id = ?";
                PreparedStatement ps = conexao.prepareStatement(sql);
                ps.setTimestamp(1, Timestamp.valueOf(java.time.LocalDateTime.now()));
                ps.setInt(2, id);
                
                ps.executeUpdate();
                ps.close();
                close();
                status = true;
            }
        } catch (SQLException e) {
            System.err.println("Erro ao marcar como concluído: " + e.getMessage());
        }
        return status;
    }

    // Desfazer conclusão - CORRIGIDO
    public boolean desfazerConclusao(int id) {
        boolean status = false;
        try {
            if (conectar()) {
                String sql = "UPDATE calendario SET concluido = false, data_atualizacao = ? WHERE id = ?";
                PreparedStatement ps = conexao.prepareStatement(sql);
                ps.setTimestamp(1, Timestamp.valueOf(java.time.LocalDateTime.now()));
                ps.setInt(2, id);
                
                ps.executeUpdate();
                ps.close();
                close();
                status = true;
            }
        } catch (SQLException e) {
            System.err.println("Erro ao desfazer conclusão: " + e.getMessage());
        }
        return status;
    }

    // Método auxiliar para mapear ResultSet para objeto Calendario - CORRIGIDO
    private Calendario mapearEvento(ResultSet rs) throws SQLException {
        return new Calendario(
            rs.getInt("id"),
            rs.getString("titulo"),
            rs.getString("descricao"),
            rs.getDate("data") != null ? rs.getDate("data").toLocalDate() : null,
            rs.getTimestamp("data_hora") != null ? rs.getTimestamp("data_hora").toLocalDateTime() : null,
            rs.getString("tipo"),
            rs.getBoolean("concluido"), // CORRIGIDO: concluido
            rs.getString("cor"),
            rs.getString("localizacao"),
            rs.getString("prioridade"),
            rs.getBoolean("notificar"),
            rs.getTimestamp("data_notificacao") != null ? rs.getTimestamp("data_notificacao").toLocalDateTime() : null,
            rs.getString("repeticao"),
            rs.getDate("data_fim") != null ? rs.getDate("data_fim").toLocalDate() : null,
            rs.getInt("usuario_id"),
            rs.getTimestamp("data_criacao") != null ? rs.getTimestamp("data_criacao").toLocalDateTime() : null,
            rs.getTimestamp("data_atualizacao") != null ? rs.getTimestamp("data_atualizacao").toLocalDateTime() : null
        );
    }
}