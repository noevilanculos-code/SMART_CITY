package model;

import core.Util;

public class PasseTransporte {
    private int id;
    private String cidadaoNome;
    private String tipoPasse;
    private String zona;
    private double valor;
    private String estado;
    private String dataPedido;
    private String validadeInicio;
    private String validadeFim;
    private String metodoPagamento;
    private String referenciaPagamento;
    private String observacoes;

    public PasseTransporte(int id, String cidadaoNome, String tipoPasse, String zona, double valor, String estado,
                           String dataPedido, String validadeInicio, String validadeFim, String metodoPagamento,
                           String referenciaPagamento, String observacoes) {
        this.id = id;
        this.cidadaoNome = cidadaoNome;
        this.tipoPasse = tipoPasse;
        this.zona = zona;
        this.valor = valor;
        this.estado = estado;
        this.dataPedido = dataPedido;
        this.validadeInicio = validadeInicio == null ? "-" : validadeInicio;
        this.validadeFim = validadeFim == null ? "-" : validadeFim;
        this.metodoPagamento = metodoPagamento == null ? "" : metodoPagamento;
        this.referenciaPagamento = referenciaPagamento == null ? "" : referenciaPagamento;
        this.observacoes = observacoes == null ? "" : observacoes;
    }

    public int getId() { return id; }
    public String getCidadaoNome() { return cidadaoNome; }
    public String getTipoPasse() { return tipoPasse; }
    public String getZona() { return zona; }
    public double getValor() { return valor; }
    public String getEstado() { return estado; }
    public String getDataPedido() { return dataPedido; }
    public String getValidadeInicio() { return validadeInicio; }
    public String getValidadeFim() { return validadeFim; }
    public String getMetodoPagamento() { return metodoPagamento; }
    public String getReferenciaPagamento() { return referenciaPagamento; }
    public String getObservacoes() { return observacoes; }

    public String paraLinha() {
        return id + "|" + Util.limpar(cidadaoNome) + "|" + Util.limpar(tipoPasse) + "|"
                + Util.limpar(zona) + "|" + valor + "|" + Util.limpar(estado) + "|"
                + Util.limpar(dataPedido) + "|" + Util.limpar(validadeInicio) + "|"
                + Util.limpar(validadeFim) + "|" + Util.limpar(metodoPagamento) + "|"
                + Util.limpar(referenciaPagamento) + "|" + Util.limpar(observacoes);
    }

    public static PasseTransporte fromLinha(String linha) {
        String[] p = linha.split("\\|", -1);
        return new PasseTransporte(Integer.parseInt(p[0]), p[1], p[2], p[3], Double.parseDouble(p[4]),
                p[5], p[6], p.length > 7 ? p[7] : "-", p.length > 8 ? p[8] : "-",
                p.length > 9 ? p[9] : "", p.length > 10 ? p[10] : "", p.length > 11 ? p[11] : "");
    }

    @Override
    public String toString() {
        return tipoPasse + " - " + cidadaoNome;
    }

    @Override
    public boolean equals(Object outro) {
        if (this == outro) return true;
        if (outro == null || getClass() != outro.getClass()) return false;
        return id == ((PasseTransporte) outro).id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
