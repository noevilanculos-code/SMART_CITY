package model;

import core.Util;

public class Taxa {
    private int id;
    private String descricao;
    private double valor;
    private String cidadaoNome;
    private String estado;
    private String dataPagamento;
    private String metodoPagamento;
    private String referenciaPagamento;
    private String observacoes;

    public Taxa(int id, String descricao, double valor, String cidadaoNome, String estado, String dataPagamento) {
        this(id, descricao, valor, cidadaoNome, estado, dataPagamento, "", "", "");
    }

    public Taxa(int id, String descricao, double valor, String cidadaoNome, String estado, String dataPagamento,
                String metodoPagamento, String referenciaPagamento, String observacoes) {
        this.id = id; this.descricao = descricao; this.valor = valor; this.cidadaoNome = cidadaoNome;
        this.estado = estado; this.dataPagamento = dataPagamento;
        this.metodoPagamento = metodoPagamento == null ? "" : metodoPagamento;
        this.referenciaPagamento = referenciaPagamento == null ? "" : referenciaPagamento;
        this.observacoes = observacoes == null ? "" : observacoes;
    }

    public int getId() { return id; }
    public String getDescricao() { return descricao; }
    public double getValor() { return valor; }
    public String getCidadaoNome() { return cidadaoNome; }
    public String getEstado() { return estado; }
    public String getDataPagamento() { return dataPagamento; }
    public String getMetodoPagamento() { return metodoPagamento; }
    public String getReferenciaPagamento() { return referenciaPagamento; }
    public String getObservacoes() { return observacoes; }

    public String paraLinha() {
        return id + "|" + Util.limpar(descricao) + "|" + valor + "|" + Util.limpar(cidadaoNome) + "|"
                + Util.limpar(estado) + "|" + Util.limpar(dataPagamento) + "|"
                + Util.limpar(metodoPagamento) + "|" + Util.limpar(referenciaPagamento) + "|"
                + Util.limpar(observacoes);
    }

    public static Taxa fromLinha(String linha) {
        String[] p = linha.split("\\|", -1);
        return new Taxa(Integer.parseInt(p[0]), p[1], Double.parseDouble(p[2]), p[3], p[4], p[5],
                p.length > 6 ? p[6] : "", p.length > 7 ? p[7] : "", p.length > 8 ? p[8] : "");
    }

    @Override
    public String toString() { return descricao + " - " + cidadaoNome; }

    /**
     * Igualdade por identificador (id). Essencial para que o RepositorioFicheiro
     * consiga localizar corretamente um registo ao editar ou remover, mesmo que os
     * objetos tenham sido lidos do ficheiro em momentos diferentes (instâncias distintas).
     */
    @Override
    public boolean equals(Object outro) {
        if (this == outro) return true;
        if (outro == null || getClass() != outro.getClass()) return false;
        Taxa outroObjeto = (Taxa) outro;
        return id == outroObjeto.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
