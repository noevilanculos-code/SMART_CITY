package model;

import core.Util;

public class Reclamacao {
    private int id;
    private String cidadaoNome;
    private String categoria;
    private String descricao;
    private String estado;
    private String data;
    private String prioridade;
    private String responsavel;   // funcionário/departamento atribuído (pode ficar vazio)
    private String foto;          // caminho para uma foto anexada (pode ficar vazio)
    private String bairro;
    private String distrito;
    private String coordenadas;

    public Reclamacao(int id, String cidadaoNome, String categoria, String descricao, String estado,
                       String data, String prioridade, String responsavel, String foto) {
        this(id, cidadaoNome, categoria, descricao, estado, data, prioridade, responsavel, foto, "", "", "");
    }

    public Reclamacao(int id, String cidadaoNome, String categoria, String descricao, String estado,
                      String data, String prioridade, String responsavel, String foto,
                      String bairro, String distrito, String coordenadas) {
        this.id = id; this.cidadaoNome = cidadaoNome; this.categoria = categoria; this.descricao = descricao;
        this.estado = estado; this.data = data; this.prioridade = prioridade;
        this.responsavel = responsavel == null ? "" : responsavel;
        this.foto = foto == null ? "" : foto;
        this.bairro = bairro == null ? "" : bairro;
        this.distrito = distrito == null ? "" : distrito;
        this.coordenadas = coordenadas == null ? "" : coordenadas;
    }

    /** Construtor de conveniência para quando ainda não há responsável nem foto definidos. */
    public Reclamacao(int id, String cidadaoNome, String categoria, String descricao, String estado, String data, String prioridade) {
        this(id, cidadaoNome, categoria, descricao, estado, data, prioridade, "", "");
    }

    public int getId() { return id; }
    public String getCidadaoNome() { return cidadaoNome; }
    public String getCategoria() { return categoria; }
    public String getDescricao() { return descricao; }
    public String getEstado() { return estado; }
    public String getData() { return data; }
    public String getPrioridade() { return prioridade; }
    public String getResponsavel() { return responsavel; }
    public String getFoto() { return foto; }
    public String getBairro() { return bairro; }
    public String getDistrito() { return distrito; }
    public String getCoordenadas() { return coordenadas; }
    public boolean temFoto() { return foto != null && !foto.isBlank(); }

    public String paraLinha() {
        return id + "|" + Util.limpar(cidadaoNome) + "|" + Util.limpar(categoria) + "|" + Util.limpar(descricao) + "|"
                + Util.limpar(estado) + "|" + Util.limpar(data) + "|" + Util.limpar(prioridade) + "|"
                + Util.limpar(responsavel) + "|" + Util.limpar(foto) + "|" + Util.limpar(bairro) + "|"
                + Util.limpar(distrito) + "|" + Util.limpar(coordenadas);
    }

    public static Reclamacao fromLinha(String linha) {
        String[] p = linha.split("\\|", -1);
        String responsavel = p.length > 7 ? p[7] : "";
        String foto = p.length > 8 ? p[8] : "";
        String bairro = p.length > 9 ? p[9] : "";
        String distrito = p.length > 10 ? p[10] : "";
        String coordenadas = p.length > 11 ? p[11] : "";
        return new Reclamacao(Integer.parseInt(p[0]), p[1], p[2], p[3], p[4], p[5], p[6],
                responsavel, foto, bairro, distrito, coordenadas);
    }

    @Override
    public String toString() { return categoria + " - " + cidadaoNome; }

    /**
     * Igualdade por identificador (id). Essencial para que o RepositorioFicheiro
     * consiga localizar corretamente um registo ao editar ou remover, mesmo que os
     * objetos tenham sido lidos do ficheiro em momentos diferentes (instâncias distintas).
     */
    @Override
    public boolean equals(Object outro) {
        if (this == outro) return true;
        if (outro == null || getClass() != outro.getClass()) return false;
        Reclamacao outroObjeto = (Reclamacao) outro;
        return id == outroObjeto.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
