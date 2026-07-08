package model;

import core.Util;

public class AvaliacaoServico {
    private int id;
    private String cidadaoNome;
    private String tipoRegisto;
    private int idRegisto;
    private String servico;
    private int classificacao;
    private String comentario;
    private String data;

    public AvaliacaoServico(int id, String cidadaoNome, String tipoRegisto, int idRegisto, String servico,
                            int classificacao, String comentario, String data) {
        this.id = id;
        this.cidadaoNome = cidadaoNome;
        this.tipoRegisto = tipoRegisto;
        this.idRegisto = idRegisto;
        this.servico = servico;
        this.classificacao = classificacao;
        this.comentario = comentario == null ? "" : comentario;
        this.data = data;
    }

    public int getId() { return id; }
    public String getCidadaoNome() { return cidadaoNome; }
    public String getTipoRegisto() { return tipoRegisto; }
    public int getIdRegisto() { return idRegisto; }
    public String getServico() { return servico; }
    public int getClassificacao() { return classificacao; }
    public String getComentario() { return comentario; }
    public String getData() { return data; }

    public String paraLinha() {
        return id + "|" + Util.limpar(cidadaoNome) + "|" + Util.limpar(tipoRegisto) + "|"
                + idRegisto + "|" + Util.limpar(servico) + "|" + classificacao + "|"
                + Util.limpar(comentario) + "|" + Util.limpar(data);
    }

    public static AvaliacaoServico fromLinha(String linha) {
        String[] p = linha.split("\\|", -1);
        return new AvaliacaoServico(Integer.parseInt(p[0]), p[1], p[2], Integer.parseInt(p[3]),
                p[4], Integer.parseInt(p[5]), p.length > 6 ? p[6] : "", p.length > 7 ? p[7] : "-");
    }

    @Override
    public String toString() {
        return servico + " (" + classificacao + "/5)";
    }

    @Override
    public boolean equals(Object outro) {
        if (this == outro) return true;
        if (outro == null || getClass() != outro.getClass()) return false;
        return id == ((AvaliacaoServico) outro).id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
