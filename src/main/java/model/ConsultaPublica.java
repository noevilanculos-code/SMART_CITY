package model;

import core.Util;

public class ConsultaPublica {
    private int id;
    private String titulo;
    private String pergunta;
    private String bairroAlvo;
    private String prazo;
    private String estado;

    public ConsultaPublica(int id, String titulo, String pergunta, String bairroAlvo, String prazo, String estado) {
        this.id = id;
        this.titulo = titulo;
        this.pergunta = pergunta;
        this.bairroAlvo = bairroAlvo;
        this.prazo = prazo;
        this.estado = estado;
    }

    public int getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getPergunta() { return pergunta; }
    public String getBairroAlvo() { return bairroAlvo; }
    public String getPrazo() { return prazo; }
    public String getEstado() { return estado; }

    public String paraLinha() {
        return id + "|" + Util.limpar(titulo) + "|" + Util.limpar(pergunta) + "|"
                + Util.limpar(bairroAlvo) + "|" + Util.limpar(prazo) + "|" + Util.limpar(estado);
    }

    public static ConsultaPublica fromLinha(String linha) {
        String[] p = linha.split("\\|", -1);
        return new ConsultaPublica(Integer.parseInt(p[0]), p[1], p[2], p[3], p[4], p[5]);
    }

    @Override
    public String toString() {
        return titulo;
    }

    @Override
    public boolean equals(Object outro) {
        if (this == outro) return true;
        if (outro == null || getClass() != outro.getClass()) return false;
        return id == ((ConsultaPublica) outro).id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
