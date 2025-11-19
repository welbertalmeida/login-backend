package service;

//ARRUMAR ESSA BOMBA

import com.azure.ai.documentintelligence.DocumentIntelligenceClient;
import com.azure.ai.documentintelligence.DocumentIntelligenceClientBuilder;
import com.azure.ai.documentintelligence.models.AnalyzeDocumentOptions;
import com.azure.ai.documentintelligence.models.AnalyzeResult;
import com.azure.core.credential.AzureKeyCredential;
import com.azure.core.util.BinaryData;
import com.azure.core.util.polling.SyncPoller;

import java.util.*;
import java.io.InputStream;

public class AzureDocumentService {
    
    private final DocumentIntelligenceClient client;
    private final String endpoint;
    private final String apiKey;
    
    public AzureDocumentService() {
        this.endpoint = System.getenv("AZURE_DOCUMENT_INTELLIGENCE_ENDPOINT");
        this.apiKey = System.getenv("AZURE_DOCUMENT_INTELLIGENCE_KEY");
        
        if (endpoint == null || apiKey == null) {
            throw new IllegalStateException("Azure Document Intelligence credentials not configured. " +
                "Set AZURE_DOCUMENT_INTELLIGENCE_ENDPOINT and AZURE_DOCUMENT_INTELLIGENCE_KEY environment variables.");
        }
        
        this.client = new DocumentIntelligenceClientBuilder()
            .endpoint(endpoint)
            .credential(new com.azure.core.credential.AzureKeyCredential(apiKey))
            .buildClient();
    }
    
    
    public Map<String, Object> analyzeDocument(byte[] fileBytes, String fileName) {
        try {
            System.out.println("Iniciando análise do documento...");

            BinaryData documentData = BinaryData.fromBytes(fileBytes);

            // CORREÇÃO: usar AnalyzeDocumentOptions com BinaryData
            AnalyzeDocumentOptions options = new AnalyzeDocumentOptions(documentData);

            SyncPoller<AnalyzeResult, AnalyzeResult> poller =
                    client.beginAnalyzeDocument("prebuilt-layout", options);

            AnalyzeResult result = poller.getFinalResult();

            return convertAnalyzeResultToMap(result);

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao analisar documento: " + e.getMessage(), e);
        }
    }

    // ------------------------------------------------------------------------

    public Map<String, Object> analyzeDocumentFromUrl(String documentUrl) {
        try {
            System.out.println("Analisando documento por URL: " + documentUrl);

            AnalyzeDocumentOptions options = new AnalyzeDocumentOptions()
                    .setUrlSource(documentUrl);

            SyncPoller<AnalyzeResult, AnalyzeResult> poller =
                    client.beginAnalyzeDocument("prebuilt-layout", options);

            AnalyzeResult result = poller.getFinalResult();

            return convertAnalyzeResultToMap(result);

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao analisar documento por URL: " + e.getMessage());
        }
    }
    
    private Map<String, Object> convertAnalyzeResultToMap(AnalyzeResult analyzeResult) {
        Map<String, Object> resultMap = new HashMap<>();
        
        try {
            // Informações básicas
            resultMap.put("apiVersion", "2023-10-31-preview");
            resultMap.put("modelId", analyzeResult.getModelId());
            resultMap.put("content", analyzeResult.getContent());
            resultMap.put("stringIndexType", analyzeResult.getStringIndexType() != null ? 
                         analyzeResult.getStringIndexType().toString() : "utf16CodeUnit");
            
            // Extrair páginas
            if (analyzeResult.getPages() != null) {
                List<Map<String, Object>> pagesList = new ArrayList<>();
                for (com.azure.ai.documentintelligence.models.DocumentPage page : analyzeResult.getPages()) {
                    Map<String, Object> pageMap = new HashMap<>();
                    pageMap.put("pageNumber", page.getPageNumber());
                    pageMap.put("angle", page.getAngle());
                    pageMap.put("width", page.getWidth());
                    pageMap.put("height", page.getHeight());
                    pageMap.put("unit", page.getUnit() != null ? page.getUnit().toString() : "pixel");
                    
                    // Extrair linhas
                    if (page.getLines() != null) {
                        List<String> lines = new ArrayList<>();
                        for (com.azure.ai.documentintelligence.models.DocumentLine line : page.getLines()) {
                            lines.add(line.getContent());
                        }
                        pageMap.put("lines", lines);
                    }
                    
                    // Extrair palavras
                    if (page.getWords() != null) {
                        List<Map<String, Object>> wordsList = new ArrayList<>();
                        for (com.azure.ai.documentintelligence.models.DocumentWord word : page.getWords()) {
                            Map<String, Object> wordMap = new HashMap<>();
                            wordMap.put("content", word.getContent());
                            wordMap.put("confidence", word.getConfidence());
                            wordsList.add(wordMap);
                        }
                        pageMap.put("words", wordsList);
                    }
                    
                    pagesList.add(pageMap);
                }
                resultMap.put("pages", pagesList);
                System.out.println("Páginas extraídas: " + pagesList.size());
            }
            
            // Extrair parágrafos
            if (analyzeResult.getParagraphs() != null) {
                List<Map<String, Object>> paragraphsList = new ArrayList<>();
                for (com.azure.ai.documentintelligence.models.DocumentParagraph paragraph : analyzeResult.getParagraphs()) {
                    Map<String, Object> paragraphMap = new HashMap<>();
                    paragraphMap.put("content", paragraph.getContent());
                    
                    // Adicionar spans se disponíveis
                    if (paragraph.getSpans() != null && !paragraph.getSpans().isEmpty()) {
                        paragraphMap.put("spans", paragraph.getSpans());
                    }
                    
                    paragraphsList.add(paragraphMap);
                }
                resultMap.put("paragraphs", paragraphsList);
                System.out.println("Parágrafos extraídos: " + paragraphsList.size());
            }
            
            // Extrair tabelas (se houver)
            if (analyzeResult.getTables() != null) {
                List<Map<String, Object>> tablesList = new ArrayList<>();
                for (com.azure.ai.documentintelligence.models.DocumentTable table : analyzeResult.getTables()) {
                    Map<String, Object> tableMap = new HashMap<>();
                    tableMap.put("rowCount", table.getRowCount());
                    tableMap.put("columnCount", table.getColumnCount());
                    
                    // Extrair células da tabela
                    if (table.getCells() != null) {
                        List<Map<String, Object>> cellsList = new ArrayList<>();
                        for (com.azure.ai.documentintelligence.models.DocumentTableCell cell : table.getCells()) {
                            Map<String, Object> cellMap = new HashMap<>();
                            cellMap.put("content", cell.getContent());
                            cellMap.put("rowIndex", cell.getRowIndex());
                            cellMap.put("columnIndex", cell.getColumnIndex());
                            cellMap.put("rowSpan", cell.getRowSpan() != null ? cell.getRowSpan() : 1);
                            cellMap.put("columnSpan", cell.getColumnSpan() != null ? cell.getColumnSpan() : 1);
                            cellsList.add(cellMap);
                        }
                        tableMap.put("cells", cellsList);
                    }
                    
                    tablesList.add(tableMap);
                }
                resultMap.put("tables", tablesList);
                System.out.println("Tabelas extraídas: " + tablesList.size());
            }
            
            // Estilos (se houver)
            if (analyzeResult.getStyles() != null) {
                List<Map<String, Object>> stylesList = new ArrayList<>();
                for (com.azure.ai.documentintelligence.models.DocumentStyle style : analyzeResult.getStyles()) {
                    Map<String, Object> styleMap = new HashMap<>();
                    styleMap.put("confidence", style.getConfidence());
                    styleMap.put("isHandwritten", style.isHandwritten());
                    
                    if (style.getSpans() != null && !style.getSpans().isEmpty()) {
                        styleMap.put("spans", style.getSpans());
                    }
                    
                    stylesList.add(styleMap);
                }
                resultMap.put("styles", stylesList);
            }
            
            // Linguagens detectadas
            if (analyzeResult.getLanguages() != null) {
                List<Map<String, Object>> languagesList = new ArrayList<>();
                for (com.azure.ai.documentintelligence.models.DocumentLanguage language : analyzeResult.getLanguages()) {
                    Map<String, Object> languageMap = new HashMap<>();
                    languageMap.put("locale", language.getLocale());
                    languageMap.put("confidence", language.getConfidence());
                    languagesList.add(languageMap);
                }
                resultMap.put("languages", languagesList);
            }
            
            System.out.println("Conversão do resultado concluída com sucesso!");
            System.out.println("Conteúdo extraído: " + 
                (analyzeResult.getContent() != null ? analyzeResult.getContent().length() : 0) + " caracteres");
            
            return resultMap;
            
        } catch (Exception e) {
            System.err.println("Erro ao converter resultado do Azure: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Erro ao converter resultado do Azure: " + e.getMessage(), e);
        }
    }
    
    // Método fallback usando PDFBox se Azure falhar
    public Map<String, Object> analyzeDocumentWithPDFBox(byte[] fileBytes) {
        try {
            System.out.println("Usando PDFBox como fallback...");
            
            Map<String, Object> resultMap = new HashMap<>();
            
            // Usar PDFBox como fallback
            try (InputStream inputStream = new java.io.ByteArrayInputStream(fileBytes)) {
                org.apache.pdfbox.pdmodel.PDDocument document = org.apache.pdfbox.pdmodel.PDDocument.load(inputStream);
                org.apache.pdfbox.text.PDFTextStripper stripper = new org.apache.pdfbox.text.PDFTextStripper();
                
                // Configurar o stripper para melhor extração
                stripper.setSortByPosition(true);
                stripper.setWordSeparator(" ");
                stripper.setParagraphStart("\n");
                
                String text = stripper.getText(document);
                document.close();
                
                resultMap.put("content", text);
                resultMap.put("modelId", "pdfbox-fallback");
                resultMap.put("apiVersion", "pdfbox-2.0.29");
                
                // Criar estrutura de páginas simulada
                List<Map<String, Object>> pagesList = new ArrayList<>();
                String[] lines = text.split("\n");
                
                Map<String, Object> pageMap = new HashMap<>();
                pageMap.put("pageNumber", 1);
                pageMap.put("lines", Arrays.asList(lines));
                pageMap.put("wordCount", text.split("\\s+").length);
                pagesList.add(pageMap);
                
                resultMap.put("pages", pagesList);
                
                System.out.println("PDFBox processou o documento com sucesso.");
                System.out.println("Linhas extraídas: " + lines.length);
                System.out.println("Palavras extraídas: " + text.split("\\s+").length);
                System.out.println("Caracteres extraídos: " + text.length());
                
                return resultMap;
            }
            
        } catch (Exception e) {
            System.err.println("Erro ao processar PDF com PDFBox: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Erro ao processar PDF com PDFBox: " + e.getMessage(), e);
        }
    }
    
    public boolean isConfigured() {
        return endpoint != null && apiKey != null && 
               !endpoint.trim().isEmpty() && !apiKey.trim().isEmpty();
    }
    
    public Map<String, Object> getServiceInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("configured", isConfigured());
        info.put("endpoint", endpoint != null ? maskEndpoint(endpoint) : "null");
        info.put("apiKey", apiKey != null ? "***" + (apiKey.length() > 4 ? apiKey.substring(apiKey.length() - 4) : "****") : "null");
        info.put("version", "1.0.6");
        info.put("service", "Azure Document Intelligence");
        return info;
    }
    
    private String maskEndpoint(String endpoint) {
        if (endpoint == null) return "null";
        try {
            // Mascarar parte do endpoint por segurança
            if (endpoint.length() > 20) {
                return endpoint.substring(0, 15) + "***" + endpoint.substring(endpoint.length() - 5);
            }
            return endpoint;
        } catch (Exception e) {
            return "***";
        }
    }

    // Método para testar a conexão (versão simplificada)
    public Map<String, Object> testConnection() {
        Map<String, Object> result = new HashMap<>();
        try {
            if (!isConfigured()) {
                result.put("success", false);
                result.put("error", "Serviço não configurado");
                return result;
            }
            
            System.out.println("Testando configuração do cliente Azure Document Intelligence...");
            
            // Apenas testar se o cliente pode ser inicializado
            // Não tentar analisar um documento real
            result.put("success", true);
            result.put("message", "Cliente Azure Document Intelligence configurado com sucesso");
            result.put("endpoint", maskEndpoint(endpoint));
            result.put("configured", true);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", "Falha na configuração: " + e.getMessage());
            System.err.println("Erro no teste de conexão: " + e.getMessage());
        }
        
        return result;
    }
    
    // Método para testar com um PDF simples
    public Map<String, Object> testWithSamplePDF() {
        Map<String, Object> result = new HashMap<>();
        try {
            if (!isConfigured()) {
                result.put("success", false);
                result.put("error", "Serviço não configurado");
                return result;
            }
            
            // Criar um conteúdo de texto simples para teste
            String testContent = "EXTRATO BANCÁRIO TESTE\n" +
                               "Banco: Banco Teste\n" +
                               "Agência: 0001 Conta: 12345-6\n" +
                               "Cliente: João Silva\n" +
                               "Período: 01/11/2023 a 30/11/2023\n\n" +
                               "10/11/2023\n" +
                               "Compra no débito: SUPERMERCADO ABC R$ 150,00\n" +
                               "Saldo: R$ 1.850,00\n\n" +
                               "15/11/2023\n" +
                               "Pix recebido: Maria Santos R$ 300,00\n" +
                               "Saldo: R$ 2.150,00\n\n" +
                               "20/11/2023\n" +
                               "Compra no débito: POSTO SHELL R$ 100,00\n" +
                               "Saldo: R$ 2.050,00";
            
            byte[] testDocument = testContent.getBytes(java.nio.charset.StandardCharsets.UTF_8);
            
            System.out.println("Testando análise com documento de exemplo...");
            Map<String, Object> analysisResult = analyzeDocument(testDocument, "teste.txt");
            
            result.put("success", true);
            result.put("message", "Análise de teste realizada com sucesso");
            result.put("contentLength", analysisResult.containsKey("content") ? 
                      ((String) analysisResult.get("content")).length() : 0);
            result.put("pages", analysisResult.containsKey("pages") ? 
                      ((List<?>) analysisResult.get("pages")).size() : 0);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", "Falha no teste com PDF: " + e.getMessage());
            System.err.println("Erro no teste com PDF: " + e.getMessage());
        }
        
        return result;
    }
}