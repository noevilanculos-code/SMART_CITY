package model;

import core.Util;

public class RequerimentoMunicipal {
    private int id;
    private String cidadaoNome;
    private String servico;
    private String descricao;
    private String documentos;
    private String departamento;
    private String prioridade;
    private String estado;
    private String dataPedido;
    private String dataLimite;
    private String responsavel;
    private String observacoes;

    public RequerimentoMunicipal(int id, String cidadaoNome, String servico, String descricao, String documentos,
                                 String departamento, String prioridade, String estado, String dataPedido,
                                 String dataLimite, String responsavel, String observacoes) {
        this.id = id;
        this.cidadaoNome = cidadaoNome;
        this.servico = servico;
        this.descricao = descricao;
        this.documentos = documentos == null ? "" : documentos;
        this.departamento = departamento == null ? "" : departamento;
        this.prioridade = prioridade == null ? "Média" : prioridade;
        this.estado = estado;
        this.dataPedido = dataPedido;
        this.dataLimite = dataLimite;
        this.responsavel = responsavel == null ? "" : responsavel;
        this.observacoes = observacoes == null ? "" : observacoes;
    }

    public int getId() { return id; }
    public String getCidadaoNome() { return cidadaoNome; }
    public String getServico() { return servico; }
    public String getDescricao() { return descricao; }
    public String getDocumentos() { return documentos; }
    public String getDepartamento() { return departamento; }
    public String getPrioridade() { return prioridade; }
    public String getEstado() { return estado; }
    public String getDataPedido() { return dataPedido; }
    public String getDataLimite() { return dataLimite; }
    public String getResponsavel() { return responsavel; }
    public String getObservacoes() { return observacoes; }

    public String paraLinha() {
        return id + "|" + Util.limpar(cidadaoNome) + "|" + Util.limpar(servico) + "|"
                + Util.limpar(descricao) + "|" + Util.limpar(documentos) + "|"
                + Util.limpar(departamento) + "|" + Util.limpar(prioridade) + "|"
                + Util.limpar(estado) + "|" + Util.limpar(dataPedido) + "|"
                + Util.limpar(dataLimite) + "|" + Util.limpar(responsavel) + "|"
                + Util.limpar(observacoes);
    }

    public static RequerimentoMunicipal fromLinha(String linha) {
        String[] p = linha.split("\\|", -1);
        return new RequerimentoMunicipal(Integer.parseInt(p[0]), p[1], p[2], p[3],
                p.length > 4 ? p[4] : "", p.length > 5 ? p[5] : "",
                p.length > 6 ? p[6] : "Média", p.length > 7 ? p[7] : "Submetido",
                p.length > 8 ? p[8] : "-", p.length > 9 ? p[9] : "-",
                p.length > 10 ? p[10] : "", p.length > 11 ? p[11] : "");
    }

    @Override
    public String toString() {
        return servico + " - " + cidadaoNome;
    }

    @Override
    public boolean equals(Object outro) {
        if (this == outro) return true;
        if (outro == null || getClass() != outro.getClass()) return false;
        return id == ((RequerimentoMunicipal) outro).id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
