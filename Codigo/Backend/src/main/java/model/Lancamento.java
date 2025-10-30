package model;

public class Lancamento {
    private int id;
    private String descricao;
    private double valor;
    private String categoria;
    private String idCarteira; 
    private Boolean recorrente;
    private Boolean status; 
    private String tipo; // "receita" | "despesa"
    private String data; // "yyyy-MM-dd"

    public Lancamento() {}

    // Getters e Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public double getValor() { return valor; }
    public void setValor(double valor) { this.valor = valor; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getIdCarteira() { return idCarteira; }
    public void setIdCarteira(String idCarteira) { this.idCarteira = idCarteira; }

    public Boolean getRecorrente() { return recorrente; }
    public void setRecorrente(Boolean recorrente) { this.recorrente = recorrente; }

    public Boolean getStatus() { return status; }
    public void setStatus(Boolean status) { this.status = status; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getData() { return data; }
    public void setData(String data) { this.data = data; }
}
