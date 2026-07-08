package model;

import core.Util;

public class RecolhaLixo {
    private int id;
    private String bairro;
    private String diaSemana;
    private String hora;
    private String estado;

    public RecolhaLixo(int id, String bairro, String diaSemana, String hora, String estado) {
        this.id = id; this.bairro = bairro; this.diaSemana = diaSemana; this.hora = hora; this.estado = estado;
    }

    public int getId() { return id; }
    public String getBairro() { return bairro; }
    public String getDiaSemana() { return diaSemana; }
    public String getHora() { return hora; }
    public String getEstado() { return estado; }

    public String paraLinha() {
        return id + "|" + Util.limpar(bairro) + "|" + Util.limpar(diaSemana) + "|" + Util.limpar(hora) + "|" + Util.limpar(estado);
    }

    public static RecolhaLixo fromLinha(String linha) {
        String[] p = linha.split("\\|", -1);
        return new RecolhaLixo(Integer.parseInt(p[0]), p[1], p[2], p[3], p[4]);
    }

    @Override
    public String toString() { return bairro + " - " + diaSemana; }

    /**
     * Igualdade por identificador (id). Essencial para que o RepositorioFicheiro
     * consiga localizar corretamente um registo ao editar ou remover, mesmo que os
     * objetos tenham sido lidos do ficheiro em momentos diferentes (instâncias distintas).
     */
    @Override
    public boolean equals(Object outro) {
        if (this == outro) return true;
        if (outro == null || getClass() != outro.getClass()) return false;
        RecolhaLixo outroObjeto = (RecolhaLixo) outro;
        return id == outroObjeto.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
