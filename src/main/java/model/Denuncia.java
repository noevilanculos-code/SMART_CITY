package model;

import core.Util;

public class Denuncia {
    private int id;
    private String cidadaoNome;
    private String categoria;
    private String descricao;
    private String localizacao;
    private String estado;
    private String prioridade;
    private String departamento;
    private String data;
    private boolean anonima;
    private String foto;

    public Denuncia(int id, String cidadaoNome, String categoria, String descricao, String localizacao,
                    String estado, String prioridade, String departamento, String data, boolean anonima, String foto) {
        this.id = id;
        this.cidadaoNome = cidadaoNome == null ? "" : cidadaoNome;
        this.categoria = categoria;
        this.descricao = descricao;
        this.localizacao = localizacao;
        this.estado = estado;
        this.prioridade = prioridade;
        this.departamento = departamento == null ? "" : departamento;
        this.data = data;
        this.anonima = anonima;
        this.foto = foto == null ? "" : foto;
    }

    public int getId() { return id; }
    public String getCidadaoNome() { return cidadaoNome; }
    public String getCategoria() { return categoria; }
    public String getDescricao() { return descricao; }
    public String getLocalizacao() { return localizacao; }
    public String getEstado() { return estado; }
    public String getPrioridade() { return prioridade; }
    public String getDepartamento() { return departamento; }
    public String getData() { return data; }
    public boolean isAnonima() { return anonima; }
    public String getFoto() { return foto; }
    public boolean temFoto() { return foto != null && !foto.isBlank(); }

    public String getCidadaoVisivel() {
        return anonima ? "Anónimo" : cidadaoNome;
    }

    public String paraLinha() {
        return id + "|" + Util.limpar(cidadaoNome) + "|" + Util.limpar(categoria) + "|"
                + Util.limpar(descricao) + "|" + Util.limpar(localizacao) + "|" + Util.limpar(estado) + "|"
                + Util.limpar(prioridade) + "|" + Util.limpar(departamento) + "|" + Util.limpar(data) + "|"
                + anonima + "|" + Util.limpar(foto);
    }

    public static Denuncia fromLinha(String linha) {
        String[] p = linha.split("\\|", -1);
        return new Denuncia(Integer.parseInt(p[0]), p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8],
                Boolean.parseBoolean(p[9]), p.length > 10 ? p[10] : "");
    }

    @Override
    public String toString() {
        return categoria + " - " + getCidadaoVisivel();
    }

    @Override
    public boolean equals(Object outro) {
        if (this == outro) return true;
        if (outro == null || getClass() != outro.getClass()) return false;
        return id == ((Denuncia) outro).id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
