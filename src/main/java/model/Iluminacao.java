package model;

import core.Util;

public class Iluminacao {
    private int id;
    private String localizacao;
    private String estadoPoste;
    private String dataReporte;
    private boolean resolvido;

    public Iluminacao(int id, String localizacao, String estadoPoste, String dataReporte, boolean resolvido) {
        this.id = id; this.localizacao = localizacao; this.estadoPoste = estadoPoste;
        this.dataReporte = dataReporte; this.resolvido = resolvido;
    }

    public int getId() { return id; }
    public String getLocalizacao() { return localizacao; }
    public String getEstadoPoste() { return estadoPoste; }
    public String getDataReporte() { return dataReporte; }
    public boolean isResolvido() { return resolvido; }

    public String paraLinha() {
        return id + "|" + Util.limpar(localizacao) + "|" + Util.limpar(estadoPoste) + "|" + Util.limpar(dataReporte) + "|" + resolvido;
    }

    public static Iluminacao fromLinha(String linha) {
        String[] p = linha.split("\\|", -1);
        return new Iluminacao(Integer.parseInt(p[0]), p[1], p[2], p[3], Boolean.parseBoolean(p[4]));
    }

    @Override
    public String toString() { return localizacao; }

    /**
     * Igualdade por identificador (id). Essencial para que o RepositorioFicheiro
     * consiga localizar corretamente um registo ao editar ou remover, mesmo que os
     * objetos tenham sido lidos do ficheiro em momentos diferentes (instâncias distintas).
     */
    @Override
    public boolean equals(Object outro) {
        if (this == outro) return true;
        if (outro == null || getClass() != outro.getClass()) return false;
        Iluminacao outroObjeto = (Iluminacao) outro;
        return id == outroObjeto.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
