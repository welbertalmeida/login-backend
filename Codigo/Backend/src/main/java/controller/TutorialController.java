package controller;

import dao.TutorialDAO;
import model.Tutorial;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import static spark.Spark.*;

import java.util.List;

public class TutorialController {
    private final TutorialDAO tutorialDAO;
    private final Gson gson;

    public TutorialController() {
        this.tutorialDAO = new TutorialDAO();
        this.gson = new GsonBuilder()
            .setPrettyPrinting()
            .create();
        
        // Criar tabela ao inicializar
        tutorialDAO.criarTabela();
    }

    public void configureRoutes() {
        // GET - Listar todos os tutoriais
        get("/tutoriais", (req, res) -> {
            try {
                List<Tutorial> tutoriais = tutorialDAO.listarTodos();
                res.type("application/json");
                return gson.toJson(tutoriais);
            } catch (Exception e) {
                res.status(500);
                return "{\"error\": \"Erro ao buscar tutoriais: " + e.getMessage() + "\"}";
            }
        });

        // GET - Buscar tutorial por ID
        get("/tutoriais/:id", (req, res) -> {
            try {
                int id = Integer.parseInt(req.params(":id"));
                Tutorial tutorial = tutorialDAO.buscarPorId(id);
                
                if (tutorial == null) {
                    res.status(404);
                    return "{\"error\": \"Tutorial não encontrado\"}";
                }
                
                res.type("application/json");
                return gson.toJson(tutorial);
            } catch (NumberFormatException e) {
                res.status(400);
                return "{\"error\": \"ID inválido\"}";
            } catch (Exception e) {
                res.status(500);
                return "{\"error\": \"Erro ao buscar tutorial\"}";
            }
        });

        // POST - Criar novo tutorial
        post("/tutoriais", (req, res) -> {
            try {
                // Parse manual do JSON para evitar problemas com LocalDateTime
                Tutorial tutorial = parseTutorialFromJson(req.body());
                
                // Validações
                if (tutorial.getTitulo() == null || tutorial.getTitulo().trim().isEmpty()) {
                    res.status(400);
                    return "{\"error\": \"Título é obrigatório\"}";
                }
                
                // Extrair YouTube ID da URL se necessário
                if (tutorial.getYoutubeId() == null && tutorial.getUrl() != null) {
                    String youtubeId = tutorial.extractYoutubeIdFromUrl();
                    if (youtubeId != null) {
                        tutorial.setYoutubeId(youtubeId);
                    }
                }
                
                Tutorial tutorialSalvo = tutorialDAO.criarTutorial(tutorial);
                
                if (tutorialSalvo == null) {
                    res.status(500);
                    return "{\"error\": \"Erro ao criar tutorial\"}";
                }
                
                res.status(201);
                res.type("application/json");
                return gson.toJson(tutorialSalvo);
            } catch (Exception e) {
                res.status(500);
                return "{\"error\": \"Erro ao processar requisição: " + e.getMessage() + "\"}";
            }
        });

        // PUT - Atualizar tutorial
        put("/tutoriais/:id", (req, res) -> {
            try {
                int id = Integer.parseInt(req.params(":id"));
                Tutorial tutorial = parseTutorialFromJson(req.body());
                tutorial.setId(id);
                
                // Validações
                if (tutorial.getTitulo() == null || tutorial.getTitulo().trim().isEmpty()) {
                    res.status(400);
                    return "{\"error\": \"Título é obrigatório\"}";
                }
                
                boolean sucesso = tutorialDAO.atualizarTutorial(tutorial);
                
                if (!sucesso) {
                    res.status(404);
                    return "{\"error\": \"Tutorial não encontrado\"}";
                }
                
                res.type("application/json");
                return gson.toJson(tutorial);
            } catch (NumberFormatException e) {
                res.status(400);
                return "{\"error\": \"ID inválido\"}";
            } catch (Exception e) {
                res.status(500);
                return "{\"error\": \"Erro ao atualizar tutorial\"}";
            }
        });

        // DELETE - Deletar tutorial
        delete("/tutoriais/:id", (req, res) -> {
            try {
                int id = Integer.parseInt(req.params(":id"));
                boolean sucesso = tutorialDAO.deletarTutorial(id);
                
                if (!sucesso) {
                    res.status(404);
                    return "{\"error\": \"Tutorial não encontrado\"}";
                }
                
                return "{\"message\": \"Tutorial deletado com sucesso\"}";
            } catch (NumberFormatException e) {
                res.status(400);
                return "{\"error\": \"ID inválido\"}";
            } catch (Exception e) {
                res.status(500);
                return "{\"error\": \"Erro ao deletar tutorial\"}";
            }
        });

        // GET - Buscar tutoriais por título
        get("/tutoriais/buscar/:titulo", (req, res) -> {
            try {
                String titulo = req.params(":titulo");
                List<Tutorial> tutoriais = tutorialDAO.buscarPorTitulo(titulo);
                
                res.type("application/json");
                return gson.toJson(tutoriais);
            } catch (Exception e) {
                res.status(500);
                return "{\"error\": \"Erro ao buscar tutoriais\"}";
            }
        });

        // GET - Health check
        get("/tutoriais/health", (req, res) -> {
            return "{\"status\": \"OK\", \"message\": \"API de Tutoriais funcionando\"}";
        });
    }

    // Método auxiliar para parse manual do JSON
    private Tutorial parseTutorialFromJson(String json) {
        Tutorial tutorial = new Tutorial();
        
        try {
            // Remove chaves e divide por vírgulas
            String cleanJson = json.replace("{", "").replace("}", "").replace("\"", "").replace("\\", "");
            String[] pairs = cleanJson.split(",");
            
            for (String pair : pairs) {
                String[] keyValue = pair.split(":");
                if (keyValue.length == 2) {
                    String key = keyValue[0].trim();
                    String value = keyValue[1].trim();
                    
                    switch (key) {
                        case "url":
                            tutorial.setUrl(value);
                            break;
                        case "titulo":
                            tutorial.setTitulo(value);
                            break;
                        case "descricao":
                            tutorial.setDescricao(value);
                            break;
                        case "youtubeId":
                            tutorial.setYoutubeId(value);
                            break;
                        case "duracao":
                            try {
                                tutorial.setDuracao(Integer.parseInt(value));
                            } catch (NumberFormatException e) {
                                tutorial.setDuracao(0);
                            }
                            break;
                        case "id":
                            try {
                                tutorial.setId(Integer.parseInt(value));
                            } catch (NumberFormatException e) {
                                // Ignora erro de ID
                            }
                            break;
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Erro ao parse JSON: " + e.getMessage());
        }
        
        return tutorial;
    }
}