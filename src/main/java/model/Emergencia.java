package model;

import core.Util;

public class Emergencia {
    private int id;
    private String tipo;
    private String localizacao;
    private String descricao;
    private String nivelUrgencia;
    private String estado;
    private String dataHora;

    public Emergencia(int id, String tipo, String localizacao, String descricao, String nivelUrgencia, String estado, String dataHora) {
        this.id = id; this.tipo = tipo; this.localizacao = localizacao; this.descricao = descricao;
        this.nivelUrgencia = nivelUrgencia; this.estado = estado; this.dataHora = dataHora;
    }

    public int getId() { return id; }
    public String getTipo() { return tipo; }
    public String getLocalizacao() { return localizacao; }
    public String getDescricao() { return descricao; }
    public String getNivelUrgencia() { return nivelUrgencia; }
    public String getEstado() { return estado; }
    public String getDataHora() { return dataHora; }

    public String paraLinha() {
        return id + "|" + Util.limpar(tipo) + "|" + Util.limpar(localizacao) + "|" + Util.limpar(descricao) + "|"
                + Util.limpar(nivelUrgencia) + "|" + Util.limpar(estado) + "|" + Util.limpar(dataHora);
    }

    public static Emergencia fromLinha(String linha) {
        String[] p = linha.split("\\|", -1);
        return new Emergencia(Integer.parseInt(p[0]), p[1], p[2], p[3], p[4], p[5], p[6]);
    }

    @Override
    public String toString() { return tipo + " - " + localizacao; }

    /**
     * Igualdade por identificador (id). Essencial para que o RepositorioFicheiro
     * consiga localizar corretamente um registo ao editar ou remover, mesmo que os
     * objetos tenham sido lidos do ficheiro em momentos diferentes (instâncias distintas).
     */
    @Override
    public boolean equals(Object outro) {
        if (this == outro) return true;
        if (outro == null || getClass() != outro.getClass()) return false;
        Emergencia outroObjeto = (Emergencia) outro;
        return id == outroObjeto.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
