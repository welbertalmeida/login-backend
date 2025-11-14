package controller;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import model.Calendario;
import dao.CalendarioDAO;
import spark.Route;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static spark.Spark.*;

public class CalendarioController {
    private CalendarioDAO calendarioDAO;
    private Gson gson;

    public CalendarioController() {
        this.calendarioDAO = new CalendarioDAO();
        
        // Configurar Gson para lidar com LocalDate e LocalDateTime
        this.gson = new GsonBuilder()
            .registerTypeAdapter(LocalDate.class, new com.google.gson.JsonSerializer<LocalDate>() {
                @Override
                public com.google.gson.JsonElement serialize(LocalDate date, java.lang.reflect.Type type,
                        com.google.gson.JsonSerializationContext context) {
                    return new com.google.gson.JsonPrimitive(date.format(DateTimeFormatter.ISO_LOCAL_DATE));
                }
            })
            .registerTypeAdapter(LocalDateTime.class, new com.google.gson.JsonSerializer<LocalDateTime>() {
                @Override
                public com.google.gson.JsonElement serialize(LocalDateTime dateTime, java.lang.reflect.Type type,
                        com.google.gson.JsonSerializationContext context) {
                    return new com.google.gson.JsonPrimitive(dateTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
                }
            })
            .registerTypeAdapter(LocalDate.class, new com.google.gson.JsonDeserializer<LocalDate>() {
                @Override
                public LocalDate deserialize(com.google.gson.JsonElement json, java.lang.reflect.Type type,
                        com.google.gson.JsonDeserializationContext context) throws com.google.gson.JsonParseException {
                    return LocalDate.parse(json.getAsString(), DateTimeFormatter.ISO_LOCAL_DATE);
                }
            })
            .registerTypeAdapter(LocalDateTime.class, new com.google.gson.JsonDeserializer<LocalDateTime>() {
                @Override
                public LocalDateTime deserialize(com.google.gson.JsonElement json, java.lang.reflect.Type type,
                        com.google.gson.JsonDeserializationContext context) throws com.google.gson.JsonParseException {
                    return LocalDateTime.parse(json.getAsString(), DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                }
            })
            .create();
    }

    public void configureRoutes() {
        // Listar todos os eventos
        get("/calendario", listarEventos);
        
        // Listar eventos por mês
        get("/calendario/mes/:ano/:mes", listarEventosPorMes);
        
        // Buscar evento por ID
        get("/calendario/:id", buscarEvento);
        
        // Criar novo evento
        post("/calendario", criarEvento);
        
        // Atualizar evento
        put("/calendario/:id", atualizarEvento);
        
        // Excluir evento
        delete("/calendario/:id", excluirEvento);
        
        // Marcar como concluído
        put("/calendario/:id/concluir", marcarConcluido);
        
        // Desfazer conclusão
        put("/calendario/:id/desfazer-conclusao", desfazerConclusao);
    }

    private Route listarEventos = (req, res) -> {
        try {
            List<Calendario> eventos = calendarioDAO.listarEventos();
            res.type("application/json");
            return gson.toJson(eventos);
        } catch (Exception e) {
            res.status(500);
            return "{\"error\": \"Erro ao buscar eventos: " + e.getMessage() + "\"}";
        }
    };

    private Route listarEventosPorMes = (req, res) -> {
        try {
            int ano = Integer.parseInt(req.params(":ano"));
            int mes = Integer.parseInt(req.params(":mes"));
            List<Calendario> eventos = calendarioDAO.listarEventosPorMes(ano, mes);
            res.type("application/json");
            return gson.toJson(eventos);
        } catch (Exception e) {
            res.status(500);
            return "{\"error\": \"Erro ao buscar eventos do mês: " + e.getMessage() + "\"}";
        }
    };

    private Route buscarEvento = (req, res) -> {
        try {
            int id = Integer.parseInt(req.params(":id"));
            Calendario evento = calendarioDAO.buscarEvento(id);
            
            if (evento != null) {
                res.type("application/json");
                return gson.toJson(evento);
            } else {
                res.status(404);
                return "{\"error\": \"Evento não encontrado\"}";
            }
        } catch (Exception e) {
            res.status(500);
            return "{\"error\": \"Erro ao buscar evento: " + e.getMessage() + "\"}";
        }
    };

    private Route criarEvento = (req, res) -> {
        try {
            Calendario evento = gson.fromJson(req.body(), Calendario.class);
            
            // Definir valores padrão
            if (evento.getUsuarioId() == 0) {
                evento.setUsuarioId(1); // Default user ID
            }
            
            boolean sucesso = calendarioDAO.criarEvento(evento);
            
            if (sucesso) {
                res.status(201);
                return "{\"message\": \"Evento criado com sucesso\"}";
            } else {
                res.status(500);
                return "{\"error\": \"Erro ao criar evento\"}";
            }
        } catch (Exception e) {
            res.status(500);
            return "{\"error\": \"Erro ao criar evento: " + e.getMessage() + "\"}";
        }
    };

    private Route atualizarEvento = (req, res) -> {
        try {
            int id = Integer.parseInt(req.params(":id"));
            Calendario evento = gson.fromJson(req.body(), Calendario.class);
            evento.setId(id);
            
            boolean sucesso = calendarioDAO.atualizarEvento(evento);
            
            if (sucesso) {
                return "{\"message\": \"Evento atualizado com sucesso\"}";
            } else {
                res.status(500);
                return "{\"error\": \"Erro ao atualizar evento\"}";
            }
        } catch (Exception e) {
            res.status(500);
            return "{\"error\": \"Erro ao atualizar evento: " + e.getMessage() + "\"}";
        }
    };

    private Route excluirEvento = (req, res) -> {
        try {
            int id = Integer.parseInt(req.params(":id"));
            boolean sucesso = calendarioDAO.excluirEvento(id);
            
            if (sucesso) {
                return "{\"message\": \"Evento excluído com sucesso\"}";
            } else {
                res.status(500);
                return "{\"error\": \"Erro ao excluir evento\"}";
            }
        } catch (Exception e) {
            res.status(500);
            return "{\"error\": \"Erro ao excluir evento: " + e.getMessage() + "\"}";
        }
    };

    private Route marcarConcluido = (req, res) -> {
        try {
            int id = Integer.parseInt(req.params(":id"));
            boolean sucesso = calendarioDAO.marcarConcluido(id);
            
            if (sucesso) {
                return "{\"message\": \"Evento marcado como concluído\"}";
            } else {
                res.status(500);
                return "{\"error\": \"Erro ao marcar evento como concluído\"}";
            }
        } catch (Exception e) {
            res.status(500);
            return "{\"error\": \"Erro ao marcar evento como concluído: " + e.getMessage() + "\"}";
        }
    };

    private Route desfazerConclusao = (req, res) -> {
        try {
            int id = Integer.parseInt(req.params(":id"));
            boolean sucesso = calendarioDAO.desfazerConclusao(id);
            
            if (sucesso) {
                return "{\"message\": \"Conclusão desfeita com sucesso\"}";
            } else {
                res.status(500);
                return "{\"error\": \"Erro ao desfazer conclusão\"}";
            }
        } catch (Exception e) {
            res.status(500);
            return "{\"error\": \"Erro ao desfazer conclusão: " + e.getMessage() + "\"}";
        }
    };
}