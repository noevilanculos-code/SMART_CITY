package model;

import core.Util;

/** Nota/comentário interno entre departamentos, associado a um registo (reclamação, licença, ...). */
public class Comentario {
    private int id;
    private String tipoRegisto;
    private int idRegisto;
    private String autor;
    private String texto;
    private String dataHora;

    public Comentario(int id, String tipoRegisto, int idRegisto, String autor, String texto, String dataHora) {
        this.id = id; this.tipoRegisto = tipoRegisto; this.idRegisto = idRegisto;
        this.autor = autor; this.texto = texto; this.dataHora = dataHora;
    }

    public int getId() { return id; }
    public String getTipoRegisto() { return tipoRegisto; }
    public int getIdRegisto() { return idRegisto; }
    public String getAutor() { return autor; }
    public String getTexto() { return texto; }
    public String getDataHora() { return dataHora; }

    public String paraLinha() {
        return id + "|" + Util.limpar(tipoRegisto) + "|" + idRegisto + "|" + Util.limpar(autor) + "|"
                + Util.limpar(texto) + "|" + Util.limpar(dataHora);
    }

    public static Comentario fromLinha(String linha) {
        String[] p = linha.split("\\|", -1);
        return new Comentario(Integer.parseInt(p[0]), p[1], Integer.parseInt(p[2]), p[3], p[4], p[5]);
    }

    @Override
    public boolean equals(Object outro) {
        if (this == outro) return true;
        if (outro == null || getClass() != outro.getClass()) return false;
        return id == ((Comentario) outro).id;
    }

    @Override
    public int hashCode() { return Integer.hashCode(id); }
}
