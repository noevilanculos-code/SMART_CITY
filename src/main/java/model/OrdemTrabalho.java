package model;

import core.Util;

public class OrdemTrabalho {
    private int id;
    private String origemTipo;
    private int origemId;
    private String cidadaoOrigem;
    private String departamento;
    private String responsavel;
    private String zona;
    private String tarefa;
    private String estado;
    private String prioridade;
    private String dataCriacao;
    private String materiais;
    private String fotoAntes;
    private String fotoDepois;

    public OrdemTrabalho(int id, String origemTipo, int origemId, String cidadaoOrigem, String departamento,
                         String responsavel, String zona, String tarefa, String estado, String prioridade,
                         String dataCriacao, String materiais, String fotoAntes, String fotoDepois) {
        this.id = id;
        this.origemTipo = origemTipo;
        this.origemId = origemId;
        this.cidadaoOrigem = cidadaoOrigem == null ? "" : cidadaoOrigem;
        this.departamento = departamento;
        this.responsavel = responsavel == null ? "" : responsavel;
        this.zona = zona == null ? "" : zona;
        this.tarefa = tarefa;
        this.estado = estado;
        this.prioridade = prioridade;
        this.dataCriacao = dataCriacao;
        this.materiais = materiais == null ? "" : materiais;
        this.fotoAntes = fotoAntes == null ? "" : fotoAntes;
        this.fotoDepois = fotoDepois == null ? "" : fotoDepois;
    }

    public int getId() { return id; }
    public String getOrigemTipo() { return origemTipo; }
    public int getOrigemId() { return origemId; }
    public String getCidadaoOrigem() { return cidadaoOrigem; }
    public String getDepartamento() { return departamento; }
    public String getResponsavel() { return responsavel; }
    public String getZona() { return zona; }
    public String getTarefa() { return tarefa; }
    public String getEstado() { return estado; }
    public String getPrioridade() { return prioridade; }
    public String getDataCriacao() { return dataCriacao; }
    public String getMateriais() { return materiais; }
    public String getFotoAntes() { return fotoAntes; }
    public String getFotoDepois() { return fotoDepois; }

    public String paraLinha() {
        return id + "|" + Util.limpar(origemTipo) + "|" + origemId + "|" + Util.limpar(cidadaoOrigem) + "|"
                + Util.limpar(departamento) + "|" + Util.limpar(responsavel) + "|" + Util.limpar(zona) + "|"
                + Util.limpar(tarefa) + "|" + Util.limpar(estado) + "|" + Util.limpar(prioridade) + "|"
                + Util.limpar(dataCriacao) + "|" + Util.limpar(materiais) + "|" + Util.limpar(fotoAntes) + "|"
                + Util.limpar(fotoDepois);
    }

    public static OrdemTrabalho fromLinha(String linha) {
        String[] p = linha.split("\\|", -1);
        return new OrdemTrabalho(Integer.parseInt(p[0]), p[1], Integer.parseInt(p[2]), p[3], p[4], p[5], p[6],
                p[7], p[8], p[9], p[10], p[11], p.length > 12 ? p[12] : "", p.length > 13 ? p[13] : "");
    }

    @Override
    public String toString() {
        return "OT-" + String.format("%06d", id) + " - " + tarefa;
    }

    @Override
    public boolean equals(Object outro) {
        if (this == outro) return true;
        if (outro == null || getClass() != outro.getClass()) return false;
        return id == ((OrdemTrabalho) outro).id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
