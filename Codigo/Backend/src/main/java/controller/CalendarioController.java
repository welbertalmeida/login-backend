package controller;

import dao.CalendarioDAO;
import model.Calendario;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import static spark.Spark.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class CalendarioController {  
    private final CalendarioDAO calendarioDAO;
    private final Gson gson;

    public CalendarioController() {
        this.calendarioDAO = new CalendarioDAO();
        this.gson = new GsonBuilder()
            .setPrettyPrinting()
            .create();
    }

    public void configureRoutes() {
        // GET - Listar todos os eventos
        get("/calendario", (req, res) -> {
            try {
                List<Calendario> eventos = calendarioDAO.listarTodos();
                res.type("application/json");
                return gson.toJson(eventos);
            } catch (Exception e) {
                res.status(500);
                return "{\"error\": \"Erro ao buscar eventos: " + e.getMessage() + "\"}";
            }
        });

        // GET - Buscar evento por ID
        get("/calendario/:id", (req, res) -> {
            try {
                int id = Integer.parseInt(req.params(":id"));
                Calendario evento = calendarioDAO.buscarPorId(id);
                
                if (evento == null) {
                    res.status(404);
                    return "{\"error\": \"Evento não encontrado\"}";
                }
                
                res.type("application/json");
                return gson.toJson(evento);
            } catch (NumberFormatException e) {
                res.status(400);
                return "{\"error\": \"ID inválido\"}";
            } catch (Exception e) {
                res.status(500);
                return "{\"error\": \"Erro ao buscar evento\"}";
            }
        });

        // POST - Criar novo evento
        post("/calendario", (req, res) -> {
            try {
                Calendario evento = parseEventoFromJson(req.body());
                
                // Validações
                if (evento.getTitulo() == null || evento.getTitulo().trim().isEmpty()) {
                    res.status(400);
                    return "{\"error\": \"Título é obrigatório\"}";
                }
                
                if (evento.getData() == null) {
                    res.status(400);
                    return "{\"error\": \"Data é obrigatória\"}";
                }
                
                if (evento.getTipo() == null || evento.getTipo().trim().isEmpty()) {
                    res.status(400);
                    return "{\"error\": \"Tipo é obrigatório\"}";
                }
                
                Calendario eventoSaved = calendarioDAO.criarEvento(evento);
                
                if (eventoSaved == null) {
                    res.status(500);
                    return "{\"error\": \"Erro ao criar evento\"}";
                }
                
                res.status(201);
                res.type("application/json");
                return gson.toJson(eventoSaved);
            } catch (Exception e) {
                res.status(500);
                return "{\"error\": \"Erro ao processar requisição: " + e.getMessage() + "\"}";
            }
        });

        // PUT - Atualizar evento
        put("/calendario/:id", (req, res) -> {
            try {
                int id = Integer.parseInt(req.params(":id"));
                Calendario evento = parseEventoFromJson(req.body());
                evento.setId(id);
                
                // Validações
                if (evento.getTitulo() == null || evento.getTitulo().trim().isEmpty()) {
                    res.status(400);
                    return "{\"error\": \"Título é obrigatório\"}";
                }
                
                if (evento.getData() == null) {
                    res.status(400);
                    return "{\"error\": \"Data é obrigatória\"}";
                }
                
                boolean sucesso = calendarioDAO.atualizarEvento(evento);
                
                if (!sucesso) {
                    res.status(404);
                    return "{\"error\": \"Evento não encontrado\"}";
                }
                
                res.type("application/json");
                return gson.toJson(evento);
            } catch (NumberFormatException e) {
                res.status(400);
                return "{\"error\": \"ID inválido\"}";
            } catch (Exception e) {
                res.status(500);
                return "{\"error\": \"Erro ao atualizar evento\"}";
            }
        });

        // DELETE - Deletar evento
        delete("/calendario/:id", (req, res) -> {
            try {
                int id = Integer.parseInt(req.params(":id"));
                boolean sucesso = calendarioDAO.deletarEvento(id);
                
                if (!sucesso) {
                    res.status(404);
                    return "{\"error\": \"Evento não encontrado\"}";
                }
                
                return "{\"message\": \"Evento deletado com sucesso\"}";
            } catch (NumberFormatException e) {
                res.status(400);
                return "{\"error\": \"ID inválido\"}";
            } catch (Exception e) {
                res.status(500);
                return "{\"error\": \"Erro ao deletar evento\"}";
            }
        });

        // GET - Buscar eventos por data
        get("/calendario/data/:data", (req, res) -> {
            try {
                String dataStr = req.params(":data");
                LocalDate data = LocalDate.parse(dataStr);
                List<Calendario> eventos = calendarioDAO.buscarPorData(data);
                
                res.type("application/json");
                return gson.toJson(eventos);
            } catch (Exception e) {
                res.status(500);
                return "{\"error\": \"Erro ao buscar eventos por data\"}";
            }
        });

        // GET - Buscar eventos por tipo
        get("/calendario/tipo/:tipo", (req, res) -> {
            try {
                String tipo = req.params(":tipo");
                List<Calendario> eventos = calendarioDAO.buscarPorTipo(tipo);
                
                res.type("application/json");
                return gson.toJson(eventos);
            } catch (Exception e) {
                res.status(500);
                return "{\"error\": \"Erro ao buscar eventos por tipo\"}";
            }
        });

        // GET - Buscar eventos por título
        get("/calendario/buscar/:titulo", (req, res) -> {
            try {
                String titulo = req.params(":titulo");
                List<Calendario> eventos = calendarioDAO.buscarPorTitulo(titulo);
                
                res.type("application/json");
                return gson.toJson(eventos);
            } catch (Exception e) {
                res.status(500);
                return "{\"error\": \"Erro ao buscar eventos por título\"}";
            }
        });

        // GET - Buscar eventos por mês
        get("/calendario/mes/:ano/:mes", (req, res) -> {
            try {
                int ano = Integer.parseInt(req.params(":ano"));
                int mes = Integer.parseInt(req.params(":mes"));
                List<Calendario> eventos = calendarioDAO.buscarPorMes(ano, mes);
                
                res.type("application/json");
                return gson.toJson(eventos);
            } catch (NumberFormatException e) {
                res.status(400);
                return "{\"error\": \"Ano ou mês inválido\"}";
            } catch (Exception e) {
                res.status(500);
                return "{\"error\": \"Erro ao buscar eventos por mês\"}";
            }
        });

        // PUT - Marcar evento como concluído
        put("/calendario/:id/concluir", (req, res) -> {
            try {
                int id = Integer.parseInt(req.params(":id"));
                boolean sucesso = calendarioDAO.marcarConcluido(id, true);
                
                if (!sucesso) {
                    res.status(404);
                    return "{\"error\": \"Evento não encontrado\"}";
                }
                
                return "{\"message\": \"Evento marcado como concluído\"}";
            } catch (NumberFormatException e) {
                res.status(400);
                return "{\"error\": \"ID inválido\"}";
            } catch (Exception e) {
                res.status(500);
                return "{\"error\": \"Erro ao marcar evento como concluído\"}";
            }
        });

        // PUT - Marcar evento como não concluído
        put("/calendario/:id/desfazer-conclusao", (req, res) -> {
            try {
                int id = Integer.parseInt(req.params(":id"));
                boolean sucesso = calendarioDAO.marcarConcluido(id, false);
                
                if (!sucesso) {
                    res.status(404);
                    return "{\"error\": \"Evento não encontrado\"}";
                }
                
                return "{\"message\": \"Conclusão do evento desfeita\"}";
            } catch (NumberFormatException e) {
                res.status(400);
                return "{\"error\": \"ID inválido\"}";
            } catch (Exception e) {
                res.status(500);
                return "{\"error\": \"Erro ao desfazer conclusão do evento\"}";
            }
        });

        // GET - Health check
        get("/calendario/health", (req, res) -> {
            return "{\"status\": \"OK\", \"message\": \"API de Calendário funcionando\"}";
        });
    }

    // Método auxiliar para parse manual do JSON
    // NO CONTROLLER - Método melhorado
private Calendario parseEventoFromJson(String json) {
    try {
        // Usa Gson diretamente para evitar problemas
        return gson.fromJson(json, Calendario.class);
    } catch (Exception e) {
        System.err.println("Erro ao parse JSON: " + e.getMessage());
        // Fallback para parse manual se necessário
        return parseManualEventoFromJson(json);
    }
}

    // Método auxiliar para parse manual (backup)
    private Calendario parseManualEventoFromJson(String json) {
        Calendario evento = new Calendario();
        
        try {
            // Remove chaves e aspas
            String cleanJson = json.replaceAll("[{}\"]", "");
            String[] pairs = cleanJson.split(",");
            
            for (String pair : pairs) {
                String[] keyValue = pair.split(":");
                if (keyValue.length == 2) {
                    String key = keyValue[0].trim();
                    String value = keyValue[1].trim();
                    
                    switch (key) {
                        case "titulo":
                            evento.setTitulo(value);
                            break;
                        case "descricao":
                            evento.setDescricao(value);
                            break;
                        case "data":
                            try {
                                evento.setData(LocalDate.parse(value));
                            } catch (Exception e) {
                                evento.setData(LocalDate.now());
                            }
                            break;
                        case "tipo":
                            evento.setTipo(value);
                            break;
                        case "concluido":
                            evento.setConcluido(Boolean.parseBoolean(value));
                            break;
                        case "cor":
                            evento.setCor(value);
                            break;
                        case "localizacao":
                            evento.setLocalizacao(value);
                            break;
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Erro no parse manual: " + e.getMessage());
        }
        
        return evento;
    }
}