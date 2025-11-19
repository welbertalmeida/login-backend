import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.FieldNamingPolicy;

import static spark.Spark.*;

import java.util.HashMap;
import java.util.Map;

public class DocumentIntelligenceController {
    private final Gson gson;

    public DocumentIntelligenceController() {
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
                .create();
    }

    public void configureRoutes() {
        // Processar PDF com Azure Document Intelligence
        post("/document-intelligence/processar", (req, res) -> {
            try {
                // Log para debug
                System.out.println("Recebida requisição para processar documento");
                
                // Aqui você implementará a integração com Azure Document Intelligence
                // Por enquanto, retornaremos dados mockados para teste
                
                // Dados mockados para teste
                Map<String, Object> response = new HashMap<>();
                Map<String, Object> dados = new HashMap<>();
                
                dados.put("valor", 150.75);
                dados.put("descricao", "Supermercado - Compra do Mês");
                dados.put("categoria", "Alimentação");
                dados.put("data", "2024-01-15");
                
                response.put("success", true);
                response.put("dados", dados);
                
                res.type("application/json");
                return gson.toJson(response);
                
            } catch (Exception e) {
                System.err.println("Erro ao processar documento: " + e.getMessage());
                res.status(500);
                Map<String, String> error = new HashMap<>();
                error.put("error", "Erro ao processar documento: " + e.getMessage());
                return gson.toJson(error);
            }
        });

        // Health check para testar se o endpoint está funcionando
        get("/document-intelligence/health", (req, res) -> {
            res.type("application/json");
            return "{\"status\":\"serviço document intelligence está funcionando\"}";
        });
    }
}