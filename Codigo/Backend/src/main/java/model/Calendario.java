package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Calendario {
    private int id;
    private String titulo;
    private String descricao;
    private LocalDate data;
    private LocalDateTime dataHora; // Para eventos com horário específico
    private String tipo; // "lembrete", "evento", "meta", "reuniao"
    private boolean concluido;
    private String cor; // Cor para identificação visual
    private String localizacao; // Local do evento (opcional)

    // Construtores
    public Calendario() {}

    public Calendario(String titulo, String descricao, LocalDate data, String tipo) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.data = data;
        this.tipo = tipo;
        this.concluido = false;
    }

    public Calendario(String titulo, String descricao, LocalDate data, String tipo, String cor) {
        this(titulo, descricao, data, tipo);
        this.cor = cor;
    }

    // Getters e Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { 
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("Título é obrigatório");
        }
        this.titulo = titulo; 
    }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { 
        if (data == null) {
            throw new IllegalArgumentException("Data é obrigatória");
        }
        this.data = data; 
    }

    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { 
        if (tipo == null || tipo.trim().isEmpty()) {
            throw new IllegalArgumentException("Tipo é obrigatório");
        }
        this.tipo = tipo; 
    }

    public boolean isConcluido() { return concluido; }
    public void setConcluido(boolean concluido) { this.concluido = concluido; }

    public String getCor() { return cor; }
    public void setCor(String cor) { this.cor = cor; }

    public String getLocalizacao() { return localizacao; }
    public void setLocalizacao(String localizacao) { this.localizacao = localizacao; }

    // Métodos úteis
    public boolean isEventoPassado() {
        return data.isBefore(LocalDate.now());
    }

    public boolean isEventoHoje() {
        return data.isEqual(LocalDate.now());
    }

    public boolean isEventoFuturo() {
        return data.isAfter(LocalDate.now());
    }

    @Override
    public String toString() {
        return "Calendario{" +
                "id=" + id +
                ", titulo='" + titulo + '\'' +
                ", data=" + data +
                ", tipo='" + tipo + '\'' +
                ", concluido=" + concluido +
                '}';
    }

    // Método para validar os dados
    public boolean isValid() {
        return titulo != null && !titulo.trim().isEmpty() &&
               data != null &&
               tipo != null && !tipo.trim().isEmpty();
    }
}