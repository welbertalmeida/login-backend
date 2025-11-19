package model;

import java.util.List;
import java.util.Map;

public class RespostaProcessamento {
    private boolean success;
    private int totalTransacoes;
    private List<TransacaoProcessada> transacoes;
    private String message;
    private String sessionId;
    private Map<String, Object> rawResult;

    public RespostaProcessamento() {}

    public RespostaProcessamento(boolean success, int totalTransacoes, 
                               List<TransacaoProcessada> transacoes, String message,
                               String sessionId, Map<String, Object> rawResult) {
        this.success = success;
        this.totalTransacoes = totalTransacoes;
        this.transacoes = transacoes;
        this.message = message;
        this.sessionId = sessionId;
        this.rawResult = rawResult;
    }

    // Getters e Setters
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    
    public int getTotalTransacoes() { return totalTransacoes; }
    public void setTotalTransacoes(int totalTransacoes) { this.totalTransacoes = totalTransacoes; }
    
    public List<TransacaoProcessada> getTransacoes() { return transacoes; }
    public void setTransacoes(List<TransacaoProcessada> transacoes) { this.transacoes = transacoes; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    
    public Map<String, Object> getRawResult() { return rawResult; }
    public void setRawResult(Map<String, Object> rawResult) { this.rawResult = rawResult; }
}