package model;

import core.Util;

public class VotoConsulta {
    private int id;
    private int consultaId;
    private String cidadaoNome;
    private String voto;
    private String dataHora;

    public VotoConsulta(int id, int consultaId, String cidadaoNome, String voto, String dataHora) {
        this.id = id;
        this.consultaId = consultaId;
        this.cidadaoNome = cidadaoNome;
        this.voto = voto;
        this.dataHora = dataHora;
    }

    public int getId() { return id; }
    public int getConsultaId() { return consultaId; }
    public String getCidadaoNome() { return cidadaoNome; }
    public String getVoto() { return voto; }
    public String getDataHora() { return dataHora; }

    public String paraLinha() {
        return id + "|" + consultaId + "|" + Util.limpar(cidadaoNome) + "|" + Util.limpar(voto) + "|"
                + Util.limpar(dataHora);
    }

    public static VotoConsulta fromLinha(String linha) {
        String[] p = linha.split("\\|", -1);
        return new VotoConsulta(Integer.parseInt(p[0]), Integer.parseInt(p[1]), p[2], p[3], p[4]);
    }

    @Override
    public String toString() {
        return cidadaoNome + " -> " + voto;
    }

    @Override
    public boolean equals(Object outro) {
        if (this == outro) return true;
        if (outro == null || getClass() != outro.getClass()) return false;
        return id == ((VotoConsulta) outro).id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
