package model;

import java.time.LocalDate;

public class TransacaoProcessada {
    private LocalDate data;
    private String descricao;
    private double valor;
    private String tipo; // "DESPESA" ou "RECEITA"
    private String categoria;
    private String estabelecimento;
    private boolean confirmada;

    public TransacaoProcessada() {}

    public TransacaoProcessada(LocalDate data, String descricao, double valor, 
                              String tipo, String categoria, String estabelecimento) {
        this.data = data;
        this.descricao = descricao;
        this.valor = valor;
        this.tipo = tipo;
        this.categoria = categoria;
        this.estabelecimento = estabelecimento;
        this.confirmada = false;
    }

    // Getters e Setters
    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }
    
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    
    public double getValor() { return valor; }
    public void setValor(double valor) { this.valor = valor; }
    
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    
    public String getEstabelecimento() { return estabelecimento; }
    public void setEstabelecimento(String estabelecimento) { this.estabelecimento = estabelecimento; }
    
    public boolean isConfirmada() { return confirmada; }
    public void setConfirmada(boolean confirmada) { this.confirmada = confirmada; }

    @Override
    public String toString() {
        return "TransacaoProcessada{" +
                "data=" + data +
                ", descricao='" + descricao + '\'' +
                ", valor=" + valor +
                ", tipo='" + tipo + '\'' +
                ", categoria='" + categoria + '\'' +
                ", estabelecimento='" + estabelecimento + '\'' +
                ", confirmada=" + confirmada +
                '}';
    }
}