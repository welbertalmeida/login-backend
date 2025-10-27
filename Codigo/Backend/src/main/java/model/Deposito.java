package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Deposito {
    private int id;
    private double valor;
    private String data;
    private int objetivoId;

    public Deposito() {
        this.data = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }

    public Deposito(double valor, int objetivoId) {
        this();
        this.valor = valor;
        this.objetivoId = objetivoId;
    }

    // Getters e Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public double getValor() { return valor; }
    public void setValor(double valor) { this.valor = valor; }

    public String getData() { return data; }
    public void setData(String data) { this.data = data; }

    public int getObjetivoId() { return objetivoId; }
    public void setObjetivoId(int objetivoId) { this.objetivoId = objetivoId; }
}