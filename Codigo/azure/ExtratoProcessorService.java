package service;

import model.TransacaoProcessada;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

public class ExtratoProcessorService {
    
    private final Map<String, SessionData> sessoes = new ConcurrentHashMap<>();
    
    // Mapa de categorias baseadas em estabelecimentos
    private static final Map<String, String> CATEGORIAS_MAP = new HashMap<>();
    
    static {
        CATEGORIAS_MAP.put("UBER", "Transporte");
        CATEGORIAS_MAP.put("LOJAS", "Compras");
        CATEGORIAS_MAP.put("SUPERMERCADO", "Mercado");
        CATEGORIAS_MAP.put("DROGARIA", "Saúde");
    }

    public List<TransacaoProcessada> extrairTransacoes(String textoExtrato) {
        List<TransacaoProcessada> transacoes = new ArrayList<>();
        
        if (textoExtrato == null || textoExtrato.trim().isEmpty()) {
            System.out.println("Texto do extrato está vazio ou nulo");
            return transacoes;
        }
        
        String[] linhas = textoExtrato.split("\n");
        System.out.println("Processando " + linhas.length + " linhas do extrato...");
        
        LocalDate dataAtual = null;

        for (int i = 0; i < linhas.length; i++) {
            String linha = linhas[i].trim();

            // Detectar data (ex: "11 de Novembro de 2025 Saldo do dia: R$ 144,93")
            LocalDate data = detectarData(linha);
            if (data != null) {
                dataAtual = data;
                System.out.println("Data detectada: " + data);
                continue;
            }

            // Ignorar linhas de saldo e cabeçalhos
            if (linha.contains("Saldo do dia:") || linha.contains("Saldo total") || 
                linha.contains("Saldo disponível") || linha.contains("Saldo bloqueado") ||
                linha.contains("Valor") || linha.contains("Saldo por transação")) {
                continue;
            }

            // Verificar se é linha de transação
            if (isLinhaTransacao(linha) && dataAtual != null) {
                System.out.println("Linha de transação detectada: " + linha);
                
                // Tentar extrair transação
                TransacaoProcessada transacao = extrairTransacao(dataAtual, linha, linhas, i);
                if (transacao != null) {
                    transacoes.add(transacao);
                    System.out.println("Transação extraída: " + transacao.getDescricao() + " - R$ " + transacao.getValor());
                }
            }
        }

        System.out.println("Total de transações extraídas: " + transacoes.size());
        return transacoes;
    }

    private LocalDate detectarData(String linha) {
        // Padrão: "11 de Novembro de 2025 Saldo do dia:"
        Pattern pattern = Pattern.compile("(\\d{1,2}) de (\\w+) de (\\d{4}) Saldo do dia:");
        Matcher matcher = pattern.matcher(linha);
        
        if (matcher.find()) {
            try {
                int dia = Integer.parseInt(matcher.group(1));
                String mes = matcher.group(2);
                int ano = Integer.parseInt(matcher.group(3));
                
                int mesNumero = mesParaNumero(mes);
                
                return LocalDate.of(ano, mesNumero, dia);
            } catch (Exception e) {
                System.err.println("Erro ao converter data: " + e.getMessage());
            }
        }
        
        return null;
    }

    private int mesParaNumero(String mes) {
        switch (mes.toLowerCase()) {
            case "janeiro": return 1;
            case "fevereiro": return 2;
            case "março": return 3;
            case "marco": return 3;
            case "abril": return 4;
            case "maio": return 5;
            case "junho": return 6;
            case "julho": return 7;
            case "agosto": return 8;
            case "setembro": return 9;
            case "outubro": return 10;
            case "novembro": return 11;
            case "dezembro": return 12;
            default: 
                System.err.println("Mês não reconhecido: " + mes);
                return 1;
        }
    }

    private boolean isLinhaTransacao(String linha) {
        return linha.contains("Compra no debito:") || 
               linha.contains("Pix recebido:") || 
               linha.contains("Pix enviado:") ||
               linha.contains("Compra no débito:") ||
               linha.contains("Débito automático:") ||
               linha.contains("Transferência:");
    }

    private TransacaoProcessada extrairTransacao(LocalDate data, String linhaDescricao, 
                                                String[] linhas, int index) {
        try {
            // Limpar descrição
            String descricao = limparDescricao(linhaDescricao);
            
            // Extrair valor das próximas linhas
            ValorETipo valorETipo = extrairValor(linhas, index);
            if (valorETipo == null) {
                System.err.println("Não foi possível extrair valor para: " + descricao);
                return null;
            }
            
            // Extrair estabelecimento
            String estabelecimento = extrairEstabelecimento(descricao);
            
            // Determinar categoria
            String categoria = determinarCategoria(estabelecimento, descricao);
            
            TransacaoProcessada transacao = new TransacaoProcessada(
                data,
                descricao,
                valorETipo.valor,
                valorETipo.tipo,
                categoria,
                estabelecimento
            );
            
            System.out.println("Transação criada: " + transacao.getTipo() + " - " + 
                             estabelecimento + " - R$ " + transacao.getValor() + " - " + categoria);
            
            return transacao;
            
        } catch (Exception e) {
            System.err.println("Erro ao extrair transação da linha '" + linhaDescricao + "': " + e.getMessage());
            return null;
        }
    }

    private String limparDescricao(String descricao) {
        // Remove prefixos como "Compra no debito:" e aspas
        return descricao
            .replaceAll("^(Compra no debito:|Compra no débito:|Pix recebido:|Pix enviado:|Débito automático:|Transferência:)\\s*\"?", "")
            .replaceAll("\"$", "")
            .trim();
    }

    private ValorETipo extrairValor(String[] linhas, int indexInicio) {
        // Procurar nas próximas 3 linhas pelo valor
        for (int i = indexInicio + 1; i < Math.min(indexInicio + 4, linhas.length); i++) {
            String linha = linhas[i].trim();
            
            // Padrão: "-R$ 20,95" ou "R$ 100,00"
            Pattern pattern = Pattern.compile("(-?)R\\$\\s*([\\d.,]+)");
            Matcher matcher = pattern.matcher(linha);
            
            if (matcher.find()) {
                try {
                    String sinal = matcher.group(1);
                    String valorStr = matcher.group(2);
                    
                    double valor = parseValor(valorStr);
                    String tipo = sinal.equals("-") ? "DESPESA" : "RECEITA";
                    
                    System.out.println("Valor extraído: " + sinal + "R$ " + valor + " - Tipo: " + tipo);
                    
                    return new ValorETipo(valor, tipo);
                } catch (Exception e) {
                    System.err.println("Erro ao parsear valor: " + e.getMessage());
                }
            }
        }
        
        // Tentar encontrar na mesma linha (caso o valor esteja na linha da descrição)
        String linhaAtual = linhas[indexInicio];
        Pattern pattern = Pattern.compile("(-?)R\\$\\s*([\\d.,]+)");
        Matcher matcher = pattern.matcher(linhaAtual);
        
        if (matcher.find()) {
            try {
                String sinal = matcher.group(1);
                String valorStr = matcher.group(2);
                
                double valor = parseValor(valorStr);
                String tipo = sinal.equals("-") ? "DESPESA" : "RECEITA";
                
                return new ValorETipo(valor, tipo);
            } catch (Exception e) {
                System.err.println("Erro ao parsear valor na mesma linha: " + e.getMessage());
            }
        }
        
        return null;
    }

    private double parseValor(String valorStr) {
        try {
            // Converte "20,95" para 20.95
            // Remove pontos de milhar e substitui vírgula decimal por ponto
            String normalizado = valorStr.replace(".", "").replace(",", ".");
            return Double.parseDouble(normalizado);
        } catch (Exception e) {
            System.err.println("Erro ao converter valor: " + valorStr);
            throw new RuntimeException("Valor inválido: " + valorStr, e);
        }
    }

    private String extrairEstabelecimento(String descricao) {
        // Para compras no débito: "No estabelecimento ULTRA COFFEE BH MG LT BELO HORIZONT BRA"
        Pattern pattern = Pattern.compile("No estabelecimento\\s+([^\"]+)");
        Matcher matcher = pattern.matcher(descricao);
        
        if (matcher.find()) {
            String estabelecimentoCompleto = matcher.group(1);
            String primeiroNome = estabelecimentoCompleto.split(" ")[0];
            System.out.println("Estabelecimento extraído (débito): " + primeiroNome);
            return primeiroNome;
        }
        
        // Para Pix: "Cp :90400888-PEDRO HENRIQUE CARDOSO MAIA" ou "Cp :60701190-VELOX TICKETS"
        Pattern pixPattern = Pattern.compile("Cp\\s*:\\s*(\\d+-)?([^\"]+)");
        Matcher pixMatcher = pixPattern.matcher(descricao);
        
        if (pixMatcher.find()) {
            String nomePix = pixMatcher.group(2).split(" ")[0];
            System.out.println("Estabelecimento extraído (Pix): " + nomePix);
            return nomePix;
        }
        
        // Fallback: primeira palavra da descrição
        String primeiroNome = descricao.split(" ")[0];
        System.out.println("Estabelecimento extraído (fallback): " + primeiroNome);
        return primeiroNome;
    }

    private String determinarCategoria(String estabelecimento, String descricao) {
        // Buscar no mapa de categorias
        for (Map.Entry<String, String> entry : CATEGORIAS_MAP.entrySet()) {
            if (estabelecimento.toUpperCase().contains(entry.getKey())) {
                System.out.println("Categoria encontrada no mapa: " + entry.getValue());
                return entry.getValue();
            }
        }
        
        // Fallbacks baseados na descrição
        if (descricao.contains("Pix recebido")) {
            System.out.println("Categoria: Transferência (Pix recebido)");
            return "Transferência";
        }
        if (descricao.contains("Pix enviado")) {
            System.out.println("Categoria: Transferência (Pix enviado)");
            return "Transferência";
        }
        if (descricao.contains("Uber") || descricao.contains("UBER")) {
            System.out.println("Categoria: Transporte (Uber)");
            return "Transporte";
        }
        if (descricao.contains("Taxi") || descricao.contains("Táxi")) {
            System.out.println("Categoria: Transporte (Táxi)");
            return "Transporte";
        }
        if (descricao.contains("Posto") || descricao.contains("Combustível")) {
            System.out.println("Categoria: Transporte (Combustível)");
            return "Transporte";
        }
        if (descricao.contains("Supermercado") || descricao.contains("Mercado")) {
            System.out.println("Categoria: Mercado");
            return "Mercado";
        }
        if (descricao.contains("Restaurante") || descricao.contains("Lanchonete")) {
            System.out.println("Categoria: Alimentação");
            return "Alimentação";
        }
        if (descricao.contains("Farmácia") || descricao.contains("Drogaria")) {
            System.out.println("Categoria: Saúde");
            return "Saúde";
        }

        System.out.println("Categoria padrão: Outros");
        return "Outros";
    }

    // Métodos de gerenciamento de sessões
    public void salvarResultadoSessao(String sessionId, Map<String, Object> rawResult, 
                                     List<TransacaoProcessada> transacoes) {
        SessionData sessionData = new SessionData(rawResult, transacoes);
        sessoes.put(sessionId, sessionData);
        System.out.println("Sessão salva: " + sessionId + " com " + transacoes.size() + " transações");
    }
    
    public Map<String, Object> getRawResult(String sessionId) {
        SessionData sessionData = sessoes.get(sessionId);
        return sessionData != null ? sessionData.getRawResult() : null;
    }
    
    public List<TransacaoProcessada> getTransacoesProcessadas(String sessionId) {
        SessionData sessionData = sessoes.get(sessionId);
        return sessionData != null ? sessionData.getTransacoes() : null;
    }
    
    public int getSessoesAtivas() {
        return sessoes.size();
    }
    
    public List<TransacaoProcessada> confirmarTransacoes(String sessionId, String carteiraId, 
                                                        List<TransacaoProcessada> transacoes) {
        System.out.println("Confirmando " + transacoes.size() + " transações para carteira: " + carteiraId);
        
        List<TransacaoProcessada> confirmadas = new ArrayList<>();
        for (TransacaoProcessada transacao : transacoes) {
            try {
                // Aqui você integraria com seu backend existente de lançamentos
                criarLancamentoNoBackend(transacao, carteiraId);
                transacao.setConfirmada(true);
                confirmadas.add(transacao);
                
                System.out.println("Transação confirmada: " + transacao.getDescricao() + " - R$ " + transacao.getValor());
                
            } catch (Exception e) {
                System.err.println("Erro ao criar lançamento para: " + transacao.getDescricao() + " - " + e.getMessage());
            }
        }
        
        System.out.println("Total de transações confirmadas: " + confirmadas.size());
        return confirmadas;
    }
    
    public void limparSessao(String sessionId) {
        sessoes.remove(sessionId);
        System.out.println("Sessão removida: " + sessionId);
    }
    
    private void criarLancamentoNoBackend(TransacaoProcessada transacao, String carteiraId) {
        // TODO: Implementar integração com seu backend existente
        // Exemplo de implementação:
        
        Map<String, Object> lancamento = new HashMap<>();
        lancamento.put("data", transacao.getData().toString());
        lancamento.put("descricao", transacao.getDescricao());
        lancamento.put("valor", transacao.getValor());
        lancamento.put("tipo", transacao.getTipo());
        lancamento.put("categoria", transacao.getCategoria());
        lancamento.put("carteiraId", carteiraId);
        lancamento.put("estabelecimento", transacao.getEstabelecimento());
        lancamento.put("processadoAutomaticamente", true);
        
        // Em produção, aqui você faria uma requisição HTTP para sua API de lançamentos
        // HttpClient client = HttpClient.newHttpClient();
        // HttpRequest request = HttpRequest.newBuilder()...
        
        System.out.println("SIMULAÇÃO - Criando lançamento no backend:");
        System.out.println("  Data: " + lancamento.get("data"));
        System.out.println("  Descrição: " + lancamento.get("descricao"));
        System.out.println("  Valor: R$ " + lancamento.get("valor"));
        System.out.println("  Tipo: " + lancamento.get("tipo"));
        System.out.println("  Categoria: " + lancamento.get("categoria"));
        System.out.println("  Carteira: " + lancamento.get("carteiraId"));
    }
    
    // Método para debug - listar todas as sessões
    public Map<String, Object> getInfoSessoes() {
        Map<String, Object> info = new HashMap<>();
        info.put("totalSessoes", sessoes.size());
        
        List<Map<String, Object>> sessoesInfo = new ArrayList<>();
        for (Map.Entry<String, SessionData> entry : sessoes.entrySet()) {
            Map<String, Object> sessaoInfo = new HashMap<>();
            sessaoInfo.put("sessionId", entry.getKey());
            sessaoInfo.put("transacoes", entry.getValue().getTransacoes().size());
            sessaoInfo.put("timestamp", new Date());
            sessoesInfo.add(sessaoInfo);
        }
        
        info.put("sessoes", sessoesInfo);
        return info;
    }

    // Classes auxiliares
    private static class ValorETipo {
        double valor;
        String tipo;
        
        ValorETipo(double valor, String tipo) {
            this.valor = valor;
            this.tipo = tipo;
        }
    }
    
    private static class SessionData {
        private final Map<String, Object> rawResult;
        private final List<TransacaoProcessada> transacoes;
        
        public SessionData(Map<String, Object> rawResult, List<TransacaoProcessada> transacoes) {
            this.rawResult = rawResult;
            this.transacoes = transacoes;
        }
        
        public Map<String, Object> getRawResult() { return rawResult; }
        public List<TransacaoProcessada> getTransacoes() { return transacoes; }
    }
}