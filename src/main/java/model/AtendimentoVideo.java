package model;

import core.Util;

public class AtendimentoVideo {
    private int id;
    private String cidadaoNome;
    private String assunto;
    private String idioma;
    private boolean linguaGestual;
    private String dataPedido;
    private String dataAgendada;
    private String estado;
    private String link;
    private String observacoes;

    public AtendimentoVideo(int id, String cidadaoNome, String assunto, String idioma, boolean linguaGestual,
                            String dataPedido, String dataAgendada, String estado, String link, String observacoes) {
        this.id = id;
        this.cidadaoNome = cidadaoNome;
        this.assunto = assunto;
        this.idioma = idioma;
        this.linguaGestual = linguaGestual;
        this.dataPedido = dataPedido;
        this.dataAgendada = dataAgendada;
        this.estado = estado;
        this.link = link == null ? "" : link;
        this.observacoes = observacoes == null ? "" : observacoes;
    }

    public int getId() { return id; }
    public String getCidadaoNome() { return cidadaoNome; }
    public String getAssunto() { return assunto; }
    public String getIdioma() { return idioma; }
    public boolean isLinguaGestual() { return linguaGestual; }
    public String getDataPedido() { return dataPedido; }
    public String getDataAgendada() { return dataAgendada; }
    public String getEstado() { return estado; }
    public String getLink() { return link; }
    public String getObservacoes() { return observacoes; }

    public String paraLinha() {
        return id + "|" + Util.limpar(cidadaoNome) + "|" + Util.limpar(assunto) + "|" + Util.limpar(idioma) + "|"
                + linguaGestual + "|" + Util.limpar(dataPedido) + "|" + Util.limpar(dataAgendada) + "|"
                + Util.limpar(estado) + "|" + Util.limpar(link) + "|" + Util.limpar(observacoes);
    }

    public static AtendimentoVideo fromLinha(String linha) {
        String[] p = linha.split("\\|", -1);
        return new AtendimentoVideo(Integer.parseInt(p[0]), p[1], p[2], p[3], Boolean.parseBoolean(p[4]),
                p[5], p[6], p[7], p[8], p.length > 9 ? p[9] : "");
    }

    @Override
    public String toString() {
        return assunto + " - " + cidadaoNome;
    }

    @Override
    public boolean equals(Object outro) {
        if (this == outro) return true;
        if (outro == null || getClass() != outro.getClass()) return false;
        return id == ((AtendimentoVideo) outro).id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
