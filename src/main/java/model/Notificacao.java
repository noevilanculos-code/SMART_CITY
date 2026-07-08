package model;

import core.Util;

public class Notificacao {
    private int id;
    private String destinatarioPerfil;
    private String mensagem;
    private String dataHora;
    private boolean lida;

    public Notificacao(int id, String destinatarioPerfil, String mensagem, String dataHora, boolean lida) {
        this.id = id; this.destinatarioPerfil = destinatarioPerfil; this.mensagem = mensagem;
        this.dataHora = dataHora; this.lida = lida;
    }

    public int getId() { return id; }
    public String getDestinatarioPerfil() { return destinatarioPerfil; }
    public String getMensagem() { return mensagem; }
    public String getDataHora() { return dataHora; }
    public boolean isLida() { return lida; }

    public String paraLinha() {
        return id + "|" + Util.limpar(destinatarioPerfil) + "|" + Util.limpar(mensagem) + "|" + Util.limpar(dataHora) + "|" + lida;
    }

    public static Notificacao fromLinha(String linha) {
        String[] p = linha.split("\\|", -1);
        return new Notificacao(Integer.parseInt(p[0]), p[1], p[2], p[3], Boolean.parseBoolean(p[4]));
    }

    @Override
    public String toString() { return mensagem; }

    /**
     * Igualdade por identificador (id). Essencial para que o RepositorioFicheiro
     * consiga localizar corretamente um registo ao editar ou remover, mesmo que os
     * objetos tenham sido lidos do ficheiro em momentos diferentes (instâncias distintas).
     */
    @Override
    public boolean equals(Object outro) {
        if (this == outro) return true;
        if (outro == null || getClass() != outro.getClass()) return false;
        Notificacao outroObjeto = (Notificacao) outro;
        return id == outroObjeto.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
