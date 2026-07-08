package model;

import core.Util;

/** Um "carimbo" de mudança de estado de um registo (reclamação, licença, ...) — alimenta a linha do tempo. */
public class HistoricoEstado {
    private int id;
    private String tipoRegisto;   // ex: "RECLAMACAO", "LICENCA"
    private int idRegisto;
    private String estadoAnterior;
    private String estadoNovo;
    private String dataHora;
    private String utilizador;

    public HistoricoEstado(int id, String tipoRegisto, int idRegisto, String estadoAnterior, String estadoNovo,
                            String dataHora, String utilizador) {
        this.id = id; this.tipoRegisto = tipoRegisto; this.idRegisto = idRegisto;
        this.estadoAnterior = estadoAnterior; this.estadoNovo = estadoNovo;
        this.dataHora = dataHora; this.utilizador = utilizador;
    }

    public int getId() { return id; }
    public String getTipoRegisto() { return tipoRegisto; }
    public int getIdRegisto() { return idRegisto; }
    public String getEstadoAnterior() { return estadoAnterior; }
    public String getEstadoNovo() { return estadoNovo; }
    public String getDataHora() { return dataHora; }
    public String getUtilizador() { return utilizador; }

    public String paraLinha() {
        return id + "|" + Util.limpar(tipoRegisto) + "|" + idRegisto + "|" + Util.limpar(estadoAnterior) + "|"
                + Util.limpar(estadoNovo) + "|" + Util.limpar(dataHora) + "|" + Util.limpar(utilizador);
    }

    public static HistoricoEstado fromLinha(String linha) {
        String[] p = linha.split("\\|", -1);
        return new HistoricoEstado(Integer.parseInt(p[0]), p[1], Integer.parseInt(p[2]), p[3], p[4], p[5], p[6]);
    }

    @Override
    public boolean equals(Object outro) {
        if (this == outro) return true;
        if (outro == null || getClass() != outro.getClass()) return false;
        return id == ((HistoricoEstado) outro).id;
    }

    @Override
    public int hashCode() { return Integer.hashCode(id); }
}
