package model;

public class Tutorial {
    private int id;
    private String url;
    private String titulo;
    private String descricao;
    private String youtubeId;
    private int duracao;
    private String dataCriacao; // Mudado para String

    // Construtores
    public Tutorial() {}

    public Tutorial(String url, String titulo, String descricao, String youtubeId, int duracao) {
        this.url = url;
        this.titulo = titulo;
        this.descricao = descricao;
        this.youtubeId = youtubeId;
        this.duracao = duracao;
    }

    // Getters e Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { 
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("Título é obrigatório");
        }
        this.titulo = titulo; 
    }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public String getYoutubeId() { return youtubeId; }
    public void setYoutubeId(String youtubeId) { this.youtubeId = youtubeId; }

    public int getDuracao() { return duracao; }
    public void setDuracao(int duracao) { 
        if (duracao < 0) {
            throw new IllegalArgumentException("Duração não pode ser negativa");
        }
        this.duracao = duracao; 
    }

    public String getDataCriacao() { return dataCriacao; }
    public void setDataCriacao(String dataCriacao) { this.dataCriacao = dataCriacao; }

    // Método para extrair YouTube ID da URL
    public String extractYoutubeIdFromUrl() {
        if (url == null || url.trim().isEmpty()) return null;
        
        String videoId = null;
        String pattern = "(?<=watch\\?v=|/videos/|embed\\/|youtu.be\\/|\\/v\\/|\\/e\\/|watch\\?v%3D|watch\\?feature=player_embedded&v=|%2Fvideos%2F|embed%\u200C\u200B2F|youtu.be%2F|%2Fv%2F)[^#\\&\\?\\n]*";
        
        java.util.regex.Pattern compiledPattern = java.util.regex.Pattern.compile(pattern);
        java.util.regex.Matcher matcher = compiledPattern.matcher(url);
        
        if (matcher.find()) {
            videoId = matcher.group();
        }
        
        return videoId;
    }

    @Override
    public String toString() {
        return "Tutorial{" +
                "id=" + id +
                ", titulo='" + titulo + '\'' +
                ", youtubeId='" + youtubeId + '\'' +
                ", duracao=" + duracao +
                '}';
    }
}