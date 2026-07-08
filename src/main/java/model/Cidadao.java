package model;

import core.Util;

public class Cidadao {
    private int id;
    private String nome;
    private String nuit;
    private String bi;
    private String telefone;
    private String bairro;
    private String email;

    public Cidadao(int id, String nome, String nuit, String bi, String telefone, String bairro, String email) {
        this.id = id; this.nome = nome; this.nuit = nuit; this.bi = bi;
        this.telefone = telefone; this.bairro = bairro; this.email = email;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getNuit() { return nuit; }
    public String getBi() { return bi; }
    public String getTelefone() { return telefone; }
    public String getBairro() { return bairro; }
    public String getEmail() { return email; }

    public String paraLinha() {
        return id + "|" + Util.limpar(nome) + "|" + Util.limpar(nuit) + "|" + Util.limpar(bi) + "|"
                + Util.limpar(telefone) + "|" + Util.limpar(bairro) + "|" + Util.limpar(email);
    }

    public static Cidadao fromLinha(String linha) {
        String[] p = linha.split("\\|", -1);
        return new Cidadao(Integer.parseInt(p[0]), p[1], p[2], p[3], p[4], p[5], p[6]);
    }

    @Override
    public String toString() { return nome; }

    /**
     * Igualdade por identificador (id). Essencial para que o RepositorioFicheiro
     * consiga localizar corretamente um registo ao editar ou remover, mesmo que os
     * objetos tenham sido lidos do ficheiro em momentos diferentes (instâncias distintas).
     */
    @Override
    public boolean equals(Object outro) {
        if (this == outro) return true;
        if (outro == null || getClass() != outro.getClass()) return false;
        Cidadao outroObjeto = (Cidadao) outro;
        return id == outroObjeto.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
