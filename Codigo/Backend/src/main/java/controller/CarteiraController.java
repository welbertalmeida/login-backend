package controller;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dao.CarteiraDAO;
import model.Carteira;

import static spark.Spark.*;

import java.util.List;

public class CarteiraController {
    private final CarteiraDAO dao = new CarteiraDAO();
    private final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
            .create();

    public void configureRoutes() {

        // GET /carteiras?usuarioId=1   → lista por usuário (id_usuario é VARCHAR no BD)
        get("/carteiras", (req, res) -> {
            res.type("application/json");
            String qp = req.queryParams("usuarioId");
            if (qp == null || qp.isBlank()) {
                res.status(400);
                return "{\"error\":\"Parâmetro usuarioId é obrigatório\"}";
            }
            List<Carteira> lista = dao.listarPorUsuario(qp); // <-- aceita String
            res.status(200);
            return gson.toJson(lista);
        });

        // GET /carteiras/:id  → id é VARCHAR
        get("/carteiras/:id", (req, res) -> {
            res.type("application/json");
            String id = req.params(":id");
            Carteira c = dao.get(id);
            if (c == null) {
                res.status(404);
                return "{\"error\":\"Carteira não encontrada\"}";
            }
            return gson.toJson(c);
        });

        // POST /carteiras
        post("/carteiras", (req, res) -> {
            res.type("application/json");
            Carteira c = gson.fromJson(req.body(), Carteira.class);

            // campos do seu schema
            if (c.getIdUsuario() == null || c.getIdUsuario().isBlank()
                    || c.getNomeConta() == null || c.getNomeConta().isBlank()) {
                res.status(400);
                return "{\"error\":\"Campos obrigatórios: id_usuario, nomeConta\"}";
            }

            Carteira salvo = dao.inserir(c); // retorna a carteira salva
            if (salvo == null) {
                res.status(500);
                return "{\"error\":\"Erro ao salvar\"}";
            }
            res.status(201);
            return gson.toJson(salvo);
        });

        // PUT /carteiras/:id  → id é VARCHAR
        put("/carteiras/:id", (req, res) -> {
            res.type("application/json");
            String id = req.params(":id");
            Carteira c = gson.fromJson(req.body(), Carteira.class);
            boolean ok = dao.atualizar(id, c); // <-- assinatura (id, obj)
            if (!ok) {
                res.status(404);
                return "{\"error\":\"Carteira não encontrada\"}";
            }
            return "{\"message\":\"Atualizado\"}";
        });

        // DELETE /carteiras/:id  → id é VARCHAR
        delete("/carteiras/:id", (req, res) -> {
            String id = req.params(":id");
            boolean ok = dao.delete(id); // <-- id String
            if (!ok) {
                res.status(404);
                return "{\"error\":\"Carteira não encontrada\"}";
            }
            res.status(204);
            return "";
        });

        
    }
}
