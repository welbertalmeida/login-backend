package model;

import java.util.ArrayList;
import java.util.List;

public class Objetivo {
    private int id;
    private String nome;
    private double valor;
    private double valorInicial;
    private String data;
    private String cor;
    private String descricao;
    private String icone;
    private int idUsuario; // Novo campo
    private List<Deposito> depositos;

    public Objetivo() {
        this.depositos = new ArrayList<>();
    }

    // Getters e Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public double getValor() { return valor; }
    public void setValor(double valor) { this.valor = valor; }

    public double getValorInicial() { return valorInicial; }
    public void setValorInicial(double valorInicial) { this.valorInicial = valorInicial; }

    public String getData() { return data; }
    public void setData(String data) { this.data = data; }

    public String getCor() { return cor; }
    public void setCor(String cor) { this.cor = cor; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public String getIcone() { return icone; }
    public void setIcone(String icone) { this.icone = icone; }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public List<Deposito> getDepositos() { return depositos; }
    public void setDepositos(List<Deposito> depositos) { this.depositos = depositos; }

    public double getProgresso() {
        if (valor > 0) {
            return (valorInicial / valor) * 100;
        }
        return 0;
    }
}