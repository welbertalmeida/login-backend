package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Calendario {
    private int id;
    private String titulo;
    private String descricao;
    private LocalDate data;
    private LocalDateTime dataHora;
    private String tipo;
    private boolean concluido; // CORRIGIDO: concluido (sem 'd')
    private String cor;
    private String localizacao;
    private String prioridade;
    private boolean notificar;
    private LocalDateTime dataNotificacao;
    private String repeticao;
    private LocalDate dataFim;
    private int usuarioId;
    private LocalDateTime dataCriacao;
    private LocalDateTime dataAtualizacao;

    public Calendario() {
    }

    public Calendario(int id, String titulo, String descricao, LocalDate data, LocalDateTime dataHora, 
                     String tipo, boolean concluido, String cor, String localizacao, String prioridade,
                     boolean notificar, LocalDateTime dataNotificacao, String repeticao, LocalDate dataFim,
                     int usuarioId, LocalDateTime dataCriacao, LocalDateTime dataAtualizacao) {
        this.id = id;
        this.titulo = titulo;
        this.descricao = descricao;
        this.data = data;
        this.dataHora = dataHora;
        this.tipo = tipo;
        this.concluido = concluido; // CORRIGIDO
        this.cor = cor;
        this.localizacao = localizacao;
        this.prioridade = prioridade;
        this.notificar = notificar;
        this.dataNotificacao = dataNotificacao;
        this.repeticao = repeticao;
        this.dataFim = dataFim;
        this.usuarioId = usuarioId;
        this.dataCriacao = dataCriacao;
        this.dataAtualizacao = dataAtualizacao;
    }

    // Getters e Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }

    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    // CORRIGIDO: concluido (sem 'd')
    public boolean isConcluido() { return concluido; }
    public void setConcluido(boolean concluido) { this.concluido = concluido; }

    public String getCor() { return cor; }
    public void setCor(String cor) { this.cor = cor; }

    public String getLocalizacao() { return localizacao; }
    public void setLocalizacao(String localizacao) { this.localizacao = localizacao; }

    public String getPrioridade() { return prioridade; }
    public void setPrioridade(String prioridade) { this.prioridade = prioridade; }

    public boolean isNotificar() { return notificar; }
    public void setNotificar(boolean notificar) { this.notificar = notificar; }

    public LocalDateTime getDataNotificacao() { return dataNotificacao; }
    public void setDataNotificacao(LocalDateTime dataNotificacao) { this.dataNotificacao = dataNotificacao; }

    public String getRepeticao() { return repeticao; }
    public void setRepeticao(String repeticao) { this.repeticao = repeticao; }

    public LocalDate getDataFim() { return dataFim; }
    public void setDataFim(LocalDate dataFim) { this.dataFim = dataFim; }

    public int getUsuarioId() { return usuarioId; }
    public void setUsuarioId(int usuarioId) { this.usuarioId = usuarioId; }

    public LocalDateTime getDataCriacao() { return dataCriacao; }
    public void setDataCriacao(LocalDateTime dataCriacao) { this.dataCriacao = dataCriacao; }

    public LocalDateTime getDataAtualizacao() { return dataAtualizacao; }
    public void setDataAtualizacao(LocalDateTime dataAtualizacao) { this.dataAtualizacao = dataAtualizacao; }
}