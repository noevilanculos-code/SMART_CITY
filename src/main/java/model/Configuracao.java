package model;

import core.Util;

public class Configuracao {
    private int id;
    private String chave;
    private String valor;

    public Configuracao(int id, String chave, String valor) {
        this.id = id; this.chave = chave; this.valor = valor;
    }

    public int getId() { return id; }
    public String getChave() { return chave; }
    public String getValor() { return valor; }

    public String paraLinha() {
        return id + "|" + Util.limpar(chave) + "|" + Util.limpar(valor);
    }

    public static Configuracao fromLinha(String linha) {
        String[] p = linha.split("\\|", -1);
        return new Configuracao(Integer.parseInt(p[0]), p[1], p[2]);
    }

    @Override
    public String toString() { return chave + " = " + valor; }

    /**
     * Igualdade por identificador (id). Essencial para que o RepositorioFicheiro
     * consiga localizar corretamente um registo ao editar ou remover, mesmo que os
     * objetos tenham sido lidos do ficheiro em momentos diferentes (instâncias distintas).
     */
    @Override
    public boolean equals(Object outro) {
        if (this == outro) return true;
        if (outro == null || getClass() != outro.getClass()) return false;
        Configuracao outroObjeto = (Configuracao) outro;
        return id == outroObjeto.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
