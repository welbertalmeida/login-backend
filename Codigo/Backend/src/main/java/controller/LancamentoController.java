package controller;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.FieldNamingPolicy;
import dao.LancamentoDAO;
import model.Lancamento;

import static spark.Spark.*;

import java.util.List;

public class LancamentoController {
    private final LancamentoDAO dao;
    private final Gson gson;

    public LancamentoController() {
        this.dao = new LancamentoDAO();
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
                .create();
    }

    public void configureRoutes() {
        // Listar (com filtro opcional por ?tipo=receita|despesa)
        get("/lancamentos", (req, res) -> {
            try {
                String tipo = req.queryParams("tipo"); // null → lista tudo
                List<Lancamento> lista = dao.listar(tipo);
                res.type("application/json");
                return gson.toJson(lista);
            } catch (Exception e) {
                res.status(500);
                return "{\"error\":\"Erro ao listar lançamentos\"}";
            }
        });

        // Buscar por ID
        get("/lancamentos/:id", (req, res) -> {
            try {
                int id = Integer.parseInt(req.params(":id"));
                Lancamento l = dao.buscarPorId(id);
                if (l == null) {
                    res.status(404);
                    return "{\"error\":\"Lançamento não encontrado\"}";
                }
                res.type("application/json");
                return gson.toJson(l);
            } catch (NumberFormatException e) {
                res.status(400);
                return "{\"error\":\"ID inválido\"}";
            } catch (Exception e) {
                res.status(500);
                return "{\"error\":\"Erro ao buscar lançamento\"}";
            }
        });

        // Criar
        post("/lancamentos", (req, res) -> {
            try {
                Lancamento l = gson.fromJson(req.body(), Lancamento.class);
                if (l.getDescricao() == null || l.getDescricao().isBlank()
                        || l.getTipo() == null || l.getTipo().isBlank()
                        || l.getValor() == 0) {
                    res.status(400);
                    return "{\"error\":\"Campos obrigatórios: descricao, tipo, valor\"}";
                }
                Lancamento salvo = dao.inserir(l);
                if (salvo == null) {
                    res.status(500);
                    return "{\"error\":\"Erro ao salvar\"}";
                }
                res.status(201);
                res.type("application/json");
                return gson.toJson(salvo);
            } catch (Exception e) {
                res.status(400);
                return "{\"error\":\"JSON inválido\"}";
            }
        });

        // Atualizar
        put("/lancamentos/:id", (req, res) -> {
            try {
                int id = Integer.parseInt(req.params(":id"));
                Lancamento l = gson.fromJson(req.body(), Lancamento.class);
                boolean ok = dao.atualizar(id, l);
                if (!ok) {
                    res.status(404);
                    return "{\"error\":\"Lançamento não encontrado\"}";
                }
                res.type("application/json");
                return "{\"message\":\"Atualizado\"}";
            } catch (NumberFormatException e) {
                res.status(400);
                return "{\"error\":\"ID inválido\"}";
            } catch (Exception e) {
                res.status(400);
                return "{\"error\":\"JSON inválido\"}";
            }
        });

        // Excluir
        delete("/lancamentos/:id", (req, res) -> {
            try {
                int id = Integer.parseInt(req.params(":id"));
                boolean ok = dao.deletar(id);
                if (!ok) {
                    res.status(404);
                    return "{\"error\":\"Lançamento não encontrado\"}";
                }
                res.status(204);
                return "";
            } catch (NumberFormatException e) {
                res.status(400);
                return "{\"error\":\"ID inválido\"}";
            } catch (Exception e) {
                res.status(500);
                return "{\"error\":\"Erro ao excluir\"}";
            }
        });
    }

    
}
