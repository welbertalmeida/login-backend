package controller;

import service.ExtratoProcessorService;
import service.AzureDocumentService;
import model.TransacaoProcessada;
import model.RespostaProcessamento;
import com.google.gson.Gson;
import spark.Request;
import spark.Response;

import java.util.*;

import static spark.Spark.*;

public class ExtratoController {
    
    private final ExtratoProcessorService extratoService;
    private final AzureDocumentService azureService;
    private final Gson gson;

    public ExtratoController() {
        this.gson = new Gson();
        this.extratoService = new ExtratoProcessorService();
        this.azureService = new AzureDocumentService();
        
        setupRoutes();
    }

    private void setupRoutes() {
        // Processar extrato bancário - Upload de arquivo
        post("/api/extratos/processar-upload", (request, response) -> {
            try {
                return processarUploadArquivo(request, response);
            } catch (Exception e) {
                response.status(500);
                return gson.toJson(Map.of(
                    "error", "Erro interno: " + e.getMessage(),
                    "success", false
                ));
            }
        });

        // Processar extrato bancário - URL
        post("/api/extratos/processar-url", (request, response) -> {
            try {
                return processarUrlDocumento(request, response);
            } catch (Exception e) {
                response.status(500);
                return gson.toJson(Map.of(
                    "error", "Erro interno: " + e.getMessage(),
                    "success", false
                ));
            }
        });

        // Informações do serviço
        get("/api/extratos/info", (request, response) -> {
            try {
                Map<String, Object> serviceInfo = azureService.getServiceInfo();
                Map<String, Object> systemInfo = new HashMap<>();
                systemInfo.put("timestamp", new Date());
                systemInfo.put("javaVersion", System.getProperty("java.version"));
                
                return gson.toJson(Map.of(
                    "success", true,
                    "service", serviceInfo,
                    "system", systemInfo
                ));
            } catch (Exception e) {
                response.status(500);
                return gson.toJson(Map.of(
                    "error", "Erro ao obter informações: " + e.getMessage(),
                    "success", false
                ));
            }
        });

        // Listar transações processadas
        get("/api/extratos/transacoes/:sessionId", (request, response) -> {
            String sessionId = request.params(":sessionId");
            List<TransacaoProcessada> transacoes = extratoService.getTransacoesProcessadas(sessionId);
            
            if (transacoes != null) {
                return gson.toJson(Map.of(
                    "success", true,
                    "sessionId", sessionId,
                    "transacoes", transacoes
                ));
            } else {
                response.status(404);
                return gson.toJson(Map.of(
                    "error", "Sessão não encontrada",
                    "success", false
                ));
            }
        });

        // Confirmar e salvar transações
        post("/api/extratos/confirmar", (request, response) -> {
            try {
                return confirmarTransacoes(request, response);
            } catch (Exception e) {
                response.status(500);
                return gson.toJson(Map.of(
                    "error", "Erro ao confirmar transações: " + e.getMessage(),
                    "success", false
                ));
            }
        });

        get("/api/extratos/testar-conexao", (request, response) -> {
            try {
                Map<String, Object> testResult = azureService.testConnection();
                return gson.toJson(testResult);
            } catch (Exception e) {
                response.status(500);
                return gson.toJson(Map.of(
                    "success", false,
                    "error", "Erro ao testar conexão: " + e.getMessage()
                ));
            }
        });
    }

    private Object processarUploadArquivo(Request request, Response response) {
        try {
            // Obter arquivo do upload
            byte[] fileBytes = request.bodyAsBytes();
            
            if (fileBytes == null || fileBytes.length == 0) {
                response.status(400);
                return gson.toJson(Map.of(
                    "error", "Arquivo não enviado ou vazio",
                    "success", false
                ));
            }

            // Processar com Azure Document Intelligence
            Map<String, Object> azureResult;
            try {
                azureResult = azureService.analyzeDocument(fileBytes, "extrato.pdf");
            } catch (Exception azureError) {
                System.err.println("Azure falhou, usando PDFBox: " + azureError.getMessage());
                azureResult = azureService.analyzeDocumentWithPDFBox(fileBytes);
            }

            // Extrair conteúdo do resultado
            String textoExtraido = extractContentFromAzureResult(azureResult);
            
            // Gerar session ID único
            String sessionId = UUID.randomUUID().toString();
            
            // Extrair transações
            List<TransacaoProcessada> transacoes = extratoService.extrairTransacoes(textoExtraido);
            
            // Salvar resultados na sessão
            extratoService.salvarResultadoSessao(sessionId, azureResult, transacoes);

            RespostaProcessamento resposta = new RespostaProcessamento(
                true,
                transacoes.size(),
                transacoes,
                "PDF processado com sucesso. " + transacoes.size() + " transações extraídas.",
                sessionId,
                azureResult
            );

            response.status(200);
            return gson.toJson(resposta);

        } catch (Exception e) {
            response.status(500);
            return gson.toJson(Map.of(
                "error", "Erro ao processar arquivo PDF: " + e.getMessage(),
                "success", false
            ));
        }
    }

    private Object processarUrlDocumento(Request request, Response response) {
        try {
            Map<String, Object> body = gson.fromJson(request.body(), Map.class);
            String documentUrl = (String) body.get("documentUrl");
            
            if (documentUrl == null || documentUrl.trim().isEmpty()) {
                response.status(400);
                return gson.toJson(Map.of(
                    "error", "URL do documento não fornecida",
                    "success", false
                ));
            }

            // Processar com Azure
            Map<String, Object> azureResult = azureService.analyzeDocumentFromUrl(documentUrl);
            String textoExtraido = extractContentFromAzureResult(azureResult);
            
            // Gerar session ID
            String sessionId = UUID.randomUUID().toString();
            
            // Extrair transações
            List<TransacaoProcessada> transacoes = extratoService.extrairTransacoes(textoExtraido);
            extratoService.salvarResultadoSessao(sessionId, azureResult, transacoes);

            RespostaProcessamento resposta = new RespostaProcessamento(
                true,
                transacoes.size(),
                transacoes,
                "PDF processado com sucesso via URL. " + transacoes.size() + " transações extraídas.",
                sessionId,
                azureResult
            );

            response.status(200);
            return gson.toJson(resposta);

        } catch (Exception e) {
            response.status(500);
            return gson.toJson(Map.of(
                "error", "Erro ao processar URL: " + e.getMessage(),
                "success", false
            ));
        }
    }

    private Object confirmarTransacoes(Request request, Response response) {
        try {
            Map<String, Object> body = gson.fromJson(request.body(), Map.class);
            
            String sessionId = (String) body.get("sessionId");
            String carteiraId = (String) body.get("carteiraId");
            
            if (sessionId == null || carteiraId == null) {
                response.status(400);
                return gson.toJson(Map.of(
                    "error", "sessionId e carteiraId são obrigatórios",
                    "success", false
                ));
            }

            // Obter transações da sessão
            List<TransacaoProcessada> transacoes = extratoService.getTransacoesProcessadas(sessionId);
            
            if (transacoes == null || transacoes.isEmpty()) {
                response.status(404);
                return gson.toJson(Map.of(
                    "error", "Nenhuma transação encontrada para esta sessão",
                    "success", false
                ));
            }

            // Confirmar transações
            List<TransacaoProcessada> transacoesConfirmadas = extratoService.confirmarTransacoes(
                sessionId, carteiraId, transacoes
            );

            // Limpar sessão após confirmação
            extratoService.limparSessao(sessionId);

            return gson.toJson(Map.of(
                "success", true,
                "message", transacoesConfirmadas.size() + " transações confirmadas e salvas",
                "transacoesSalvas", transacoesConfirmadas.size(),
                "carteiraId", carteiraId,
                "sessionId", sessionId
            ));

        } catch (Exception e) {
            response.status(500);
            return gson.toJson(Map.of(
                "error", "Erro ao confirmar transações: " + e.getMessage(),
                "success", false
            ));
        }
    }

    private String extractContentFromAzureResult(Map<String, Object> azureResult) {
        // Extrair conteúdo textual do resultado do Azure
        if (azureResult.containsKey("content")) {
            return (String) azureResult.get("content");
        }
        
        // Fallback: extrair de páginas
        if (azureResult.containsKey("pages")) {
            List<Map<String, Object>> pages = (List<Map<String, Object>>) azureResult.get("pages");
            StringBuilder content = new StringBuilder();
            
            for (Map<String, Object> page : pages) {
                if (page.containsKey("lines")) {
                    List<String> lines = (List<String>) page.get("lines");
                    for (String line : lines) {
                        content.append(line).append("\n");
                    }
                }
            }
            
            return content.toString();
        }
        
        return "";
    }
}