package controller;

import dao.ObjetivoDAO;
import model.Objetivo;
import model.Deposito;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import static spark.Spark.*;

import java.lang.reflect.Type;
import java.util.List;

public class ObjetivoController {
    private final ObjetivoDAO objetivoDAO;
    private final Gson gson;

    public ObjetivoController() {
        this.objetivoDAO = new ObjetivoDAO();
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        
        // Criar tabelas ao inicializar
        objetivoDAO.criarTabelas();
    }

    public void configureRoutes() {
        // Todas as rotas API permanecem as mesmas
        // GET - Listar todos os objetivos
        get("/objetivos", (req, res) -> {
            try {
                List<Objetivo> objetivos = objetivoDAO.findAll();
                res.type("application/json");
                return gson.toJson(objetivos);
            } catch (Exception e) {
                res.status(500);
                return "{\"error\": \"Erro ao buscar objetivos: " + e.getMessage() + "\"}";
            }
        });

        // GET - Buscar objetivos não concluídos
        get("/objetivos/nao-concluidos", (req, res) -> {
            try {
                List<Objetivo> objetivos = objetivoDAO.findNaoConcluidos();
                res.type("application/json");
                return gson.toJson(objetivos);
            } catch (Exception e) {
                res.status(500);
                return "{\"error\": \"Erro ao buscar objetivos não concluídos\"}";
            }
        });

        // GET - Buscar objetivo por ID
        get("/objetivos/:id", (req, res) -> {
            try {
                int id = Integer.parseInt(req.params(":id"));
                Objetivo objetivo = objetivoDAO.findById(id);
                
                if (objetivo == null) {
                    res.status(404);
                    return "{\"error\": \"Objetivo não encontrado\"}";
                }
                
                res.type("application/json");
                return gson.toJson(objetivo);
            } catch (NumberFormatException e) {
                res.status(400);
                return "{\"error\": \"ID inválido\"}";
            } catch (Exception e) {
                res.status(500);
                return "{\"error\": \"Erro ao buscar objetivo\"}";
            }
        });

        // POST - Criar novo objetivo
        post("/objetivos", (req, res) -> {
            try {
                Type objetivoType = new TypeToken<Objetivo>(){}.getType();
                Objetivo objetivo = gson.fromJson(req.body(), objetivoType);
                
                Objetivo objetivoSalvo = objetivoDAO.save(objetivo);
                
                if (objetivoSalvo == null) {
                    res.status(500);
                    return "{\"error\": \"Erro ao criar objetivo\"}";
                }
                
                res.status(201);
                res.type("application/json");
                return gson.toJson(objetivoSalvo);
            } catch (Exception e) {
                res.status(500);
                return "{\"error\": \"Erro ao processar requisição: " + e.getMessage() + "\"}";
            }
        });

        // PUT - Atualizar objetivo existente
        put("/objetivos/:id", (req, res) -> {
            try {
                int id = Integer.parseInt(req.params(":id"));
                Type objetivoType = new TypeToken<Objetivo>(){}.getType();
                Objetivo objetivo = gson.fromJson(req.body(), objetivoType);
                objetivo.setId(id);
                
                boolean sucesso = objetivoDAO.update(objetivo);
                
                if (!sucesso) {
                    res.status(404);
                    return "{\"error\": \"Objetivo não encontrado\"}";
                }
                
                res.type("application/json");
                return gson.toJson(objetivo);
            } catch (NumberFormatException e) {
                res.status(400);
                return "{\"error\": \"ID inválido\"}";
            } catch (Exception e) {
                res.status(500);
                return "{\"error\": \"Erro ao atualizar objetivo\"}";
            }
        });

        // DELETE - Remover objetivo
        delete("/objetivos/:id", (req, res) -> {
            try {
                int id = Integer.parseInt(req.params(":id"));
                boolean sucesso = objetivoDAO.delete(id);
                
                if (!sucesso) {
                    res.status(404);
                    return "{\"error\": \"Objetivo não encontrado\"}";
                }
                
                return "{\"message\": \"Objetivo deletado com sucesso\"}";
            } catch (NumberFormatException e) {
                res.status(400);
                return "{\"error\": \"ID inválido\"}";
            } catch (Exception e) {
                res.status(500);
                return "{\"error\": \"Erro ao deletar objetivo\"}";
            }
        });

        // POST - Adicionar depósito a um objetivo
        post("/objetivos/:id/depositos", (req, res) -> {
            try {
                int objetivoId = Integer.parseInt(req.params(":id"));
                Type depositoType = new TypeToken<Deposito>(){}.getType();
                Deposito deposito = gson.fromJson(req.body(), depositoType);
                deposito.setObjetivoId(objetivoId);
                
                boolean sucesso = objetivoDAO.adicionarDeposito(deposito);
                
                if (!sucesso) {
                    res.status(500);
                    return "{\"error\": \"Erro ao adicionar depósito\"}";
                }
                
                return "{\"message\": \"Depósito adicionado com sucesso\"}";
            } catch (NumberFormatException e) {
                res.status(400);
                return "{\"error\": \"ID inválido\"}";
            } catch (Exception e) {
                res.status(500);
                return "{\"error\": \"Erro ao adicionar depósito\"}";
            }
        });

        // DELETE - Remover depósito de um objetivo
        delete("/objetivos/:id/depositos/:depositoId", (req, res) -> {
            try {
                int objetivoId = Integer.parseInt(req.params(":id"));
                int depositoId = Integer.parseInt(req.params(":depositoId"));
                
                // Primeiro buscar o objetivo
                Objetivo objetivo = objetivoDAO.findById(objetivoId);
                if (objetivo == null) {
                    res.status(404);
                    return "{\"error\": \"Objetivo não encontrado\"}";
                }
                
                // Encontrar o depósito a ser removido
                Deposito depositoRemovido = null;
                for (Deposito deposito : objetivo.getDepositos()) {
                    if (deposito.getId() == depositoId) {
                        depositoRemovido = deposito;
                        break;
                    }
                }
                
                if (depositoRemovido == null) {
                    res.status(404);
                    return "{\"error\": \"Depósito não encontrado\"}";
                }
                
                // Atualizar o objetivo
                objetivo.setValorInicial(objetivo.getValorInicial() - depositoRemovido.getValor());
                objetivo.getDepositos().removeIf(d -> d.getId() == depositoId);
                
                boolean sucesso = objetivoDAO.update(objetivo);
                
                if (!sucesso) {
                    res.status(500);
                    return "{\"error\": \"Erro ao remover depósito\"}";
                }
                
                return "{\"message\": \"Depósito removido com sucesso\"}";
                
            } catch (NumberFormatException e) {
                res.status(400);
                return "{\"error\": \"ID inválido\"}";
            } catch (Exception e) {
                res.status(500);
                return "{\"error\": \"Erro ao remover depósito\"}";
            }
        });
    }
}