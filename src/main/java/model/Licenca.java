package model;

import core.Util;

public class Licenca {
    private int id;
    private String tipo;
    private String requerente;
    private String descricao;
    private String estado;
    private String dataPedido;
    private String dataEmissao;
    private String codigoValidacao;

    public Licenca(int id, String tipo, String requerente, String descricao, String estado, String dataPedido, String dataEmissao) {
        this(id, tipo, requerente, descricao, estado, dataPedido, dataEmissao, gerarCodigo(id, tipo, requerente));
    }

    public Licenca(int id, String tipo, String requerente, String descricao, String estado, String dataPedido,
                   String dataEmissao, String codigoValidacao) {
        this.id = id; this.tipo = tipo; this.requerente = requerente; this.descricao = descricao;
        this.estado = estado; this.dataPedido = dataPedido; this.dataEmissao = dataEmissao;
        this.codigoValidacao = codigoValidacao == null || codigoValidacao.isBlank()
                ? gerarCodigo(id, tipo, requerente) : codigoValidacao;
    }

    public int getId() { return id; }
    public String getTipo() { return tipo; }
    public String getRequerente() { return requerente; }
    public String getDescricao() { return descricao; }
    public String getEstado() { return estado; }
    public String getDataPedido() { return dataPedido; }
    public String getDataEmissao() { return dataEmissao; }
    public String getCodigoValidacao() { return codigoValidacao; }

    public String paraLinha() {
        return id + "|" + Util.limpar(tipo) + "|" + Util.limpar(requerente) + "|" + Util.limpar(descricao) + "|"
                + Util.limpar(estado) + "|" + Util.limpar(dataPedido) + "|" + Util.limpar(dataEmissao) + "|"
                + Util.limpar(codigoValidacao);
    }

    public static Licenca fromLinha(String linha) {
        String[] p = linha.split("\\|", -1);
        int id = Integer.parseInt(p[0]);
        return new Licenca(id, p[1], p[2], p[3], p[4], p[5], p[6],
                p.length > 7 ? p[7] : gerarCodigo(id, p[1], p[2]));
    }

    @Override
    public String toString() { return tipo + " - " + requerente; }

    /**
     * Igualdade por identificador (id). Essencial para que o RepositorioFicheiro
     * consiga localizar corretamente um registo ao editar ou remover, mesmo que os
     * objetos tenham sido lidos do ficheiro em momentos diferentes (instâncias distintas).
     */
    @Override
    public boolean equals(Object outro) {
        if (this == outro) return true;
        if (outro == null || getClass() != outro.getClass()) return false;
        Licenca outroObjeto = (Licenca) outro;
        return id == outroObjeto.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    private static String gerarCodigo(int id, String tipo, String requerente) {
        String base = id + "-" + (tipo == null ? "" : tipo) + "-" + (requerente == null ? "" : requerente);
        return "LIC-" + String.format("%06d", id) + "-" + Integer.toHexString(Math.abs(base.hashCode())).toUpperCase();
    }
}
