package model;

public class Objetivo {
    private int id;
    private String nome;
    private double valor;
    private double valorInicial;
    private String data;
    private String cor;
    private String descricao;
    private String icone;

    // Construtor padrão
    public Objetivo() {
        this.id = -1;
        this.nome = "";
        this.valor = 0.0;
        this.valorInicial = 0.0;
        this.data = "";
        this.cor = "";
        this.descricao = "";
        this.icone = "";
    }

    // Construtor completo
    public Objetivo(int id, String nome, double valor, double valorInicial, String data, String cor, String descricao, String icone) {
        this.id = id;
        this.nome = nome;
        this.valor = valor;
        this.valorInicial = valorInicial;
        this.data = data;
        this.cor = cor;
        this.descricao = descricao;
        this.icone = icone;
    }

    // Getters e Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }

    public double getValorInicial() {
        return valorInicial;
    }

    public void setValorInicial(double valorInicial) {
        this.valorInicial = valorInicial;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }

    public String getCor() {
        return cor;
    }

    public void setCor(String cor) {
        this.cor = cor;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getIcone() {
        return icone;
    }

    public void setIcone(String icone) {
        this.icone = icone;
    }

    // toString()
    @Override
    public String toString() {
        return "Objetivo [id=" + id
                + ", nome=" + nome
                + ", valor=" + valor
                + ", valorInicial=" + valorInicial
                + ", data=" + data
                + ", cor=" + cor
                + ", descricao=" + descricao
                + ", icone=" + icone + "]";
    }
}
