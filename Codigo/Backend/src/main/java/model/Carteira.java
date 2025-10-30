package model;

// Model para carteiras — baseado na tabela 'carteiras'

public class Carteira {
    private String id;
    private String nomeConta;
    private double saldo;
    private String descricaoConta;
    private double meta;
    private String tipo;
    private String detalhes;
    private String id_icone;
    private String id_cor;
    private String idUsuario; // <- NOVO: corresponde a id_usuario no BD

    public Carteira() {}

    public Carteira(String id, String nomeConta, double saldo, String descricaoConta, double meta,
                    String tipo, String detalhes, String id_icone, String id_cor, String idUsuario) {
        this.id = id;
        this.nomeConta = nomeConta;
        this.saldo = saldo;
        this.descricaoConta = descricaoConta;
        this.meta = meta;
        this.tipo = tipo;
        this.detalhes = detalhes;
        this.id_icone = id_icone;
        this.id_cor = id_cor;
        this.idUsuario = idUsuario;
    }

    // Getters e Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNomeConta() { return nomeConta; }
    public void setNomeConta(String nomeConta) { this.nomeConta = nomeConta; }

    public double getSaldo() { return saldo; }
    public void setSaldo(double saldo) { this.saldo = saldo; }

    public String getDescricaoConta() { return descricaoConta; }
    public void setDescricaoConta(String descricaoConta) { this.descricaoConta = descricaoConta; }

    public double getMeta() { return meta; }
    public void setMeta(double meta) { this.meta = meta; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getDetalhes() { return detalhes; }
    public void setDetalhes(String detalhes) { this.detalhes = detalhes; }

    public String getIdIcone() { return id_icone; }
    public void setIdIcone(String id_icone) { this.id_icone = id_icone; }

    public String getIdCor() { return id_cor; }
    public void setIdCor(String id_cor) { this.id_cor = id_cor; }

    public String getIdUsuario() { return idUsuario; }
    public void setIdUsuario(String idUsuario) { this.idUsuario = idUsuario; }

    @Override
    public String toString() {
        return "Carteira [id=" + id +
                ", nomeConta=" + nomeConta +
                ", saldo=" + saldo +
                ", descricaoConta=" + descricaoConta +
                ", meta=" + meta +
                ", tipo=" + tipo +
                ", detalhes=" + detalhes +
                ", id_icone=" + id_icone +
                ", id_cor=" + id_cor +
                ", id_usuario=" + idUsuario + "]";
    }
}
