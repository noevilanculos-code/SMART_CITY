package model;

import core.Util;

public class LogAuditoria {
    private int id;
    private String utilizador;
    private String accao;
    private String dataHora;
    private String detalhes;
    private String ipSimulado;
    private String antes;
    private String depois;

    public LogAuditoria(int id, String utilizador, String accao, String dataHora, String detalhes) {
        this(id, utilizador, accao, dataHora, detalhes, "127.0.0.1", "", "");
    }

    public LogAuditoria(int id, String utilizador, String accao, String dataHora, String detalhes,
                        String ipSimulado, String antes, String depois) {
        this.id = id; this.utilizador = utilizador; this.accao = accao; this.dataHora = dataHora; this.detalhes = detalhes;
        this.ipSimulado = ipSimulado == null ? "127.0.0.1" : ipSimulado;
        this.antes = antes == null ? "" : antes;
        this.depois = depois == null ? "" : depois;
    }

    public int getId() { return id; }
    public String getUtilizador() { return utilizador; }
    public String getAccao() { return accao; }
    public String getDataHora() { return dataHora; }
    public String getDetalhes() { return detalhes; }
    public String getIpSimulado() { return ipSimulado; }
    public String getAntes() { return antes; }
    public String getDepois() { return depois; }

    public String paraLinha() {
        return id + "|" + Util.limpar(utilizador) + "|" + Util.limpar(accao) + "|" + Util.limpar(dataHora) + "|"
                + Util.limpar(detalhes) + "|" + Util.limpar(ipSimulado) + "|" + Util.limpar(antes) + "|"
                + Util.limpar(depois);
    }

    public static LogAuditoria fromLinha(String linha) {
        String[] p = linha.split("\\|", -1);
        return new LogAuditoria(Integer.parseInt(p[0]), p[1], p[2], p[3], p[4],
                p.length > 5 ? p[5] : "127.0.0.1", p.length > 6 ? p[6] : "", p.length > 7 ? p[7] : "");
    }

    @Override
    public String toString() { return dataHora + " - " + accao; }

    /**
     * Igualdade por identificador (id). Essencial para que o RepositorioFicheiro
     * consiga localizar corretamente um registo ao editar ou remover, mesmo que os
     * objetos tenham sido lidos do ficheiro em momentos diferentes (instâncias distintas).
     */
    @Override
    public boolean equals(Object outro) {
        if (this == outro) return true;
        if (outro == null || getClass() != outro.getClass()) return false;
        LogAuditoria outroObjeto = (LogAuditoria) outro;
        return id == outroObjeto.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
