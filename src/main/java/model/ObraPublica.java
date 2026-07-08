package model;

import core.Util;

public class ObraPublica {
    private int id;
    private String nome;
    private String localizacao;
    private String responsavel;
    private String estado;
    private double orcamento;
    private String dataInicio;
    private String dataFimPrevista;

    public ObraPublica(int id, String nome, String localizacao, String responsavel, String estado,
                        double orcamento, String dataInicio, String dataFimPrevista) {
        this.id = id; this.nome = nome; this.localizacao = localizacao; this.responsavel = responsavel;
        this.estado = estado; this.orcamento = orcamento; this.dataInicio = dataInicio; this.dataFimPrevista = dataFimPrevista;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getLocalizacao() { return localizacao; }
    public String getResponsavel() { return responsavel; }
    public String getEstado() { return estado; }
    public double getOrcamento() { return orcamento; }
    public String getDataInicio() { return dataInicio; }
    public String getDataFimPrevista() { return dataFimPrevista; }

    public String paraLinha() {
        return id + "|" + Util.limpar(nome) + "|" + Util.limpar(localizacao) + "|" + Util.limpar(responsavel) + "|"
                + Util.limpar(estado) + "|" + orcamento + "|" + Util.limpar(dataInicio) + "|" + Util.limpar(dataFimPrevista);
    }

    public static ObraPublica fromLinha(String linha) {
        String[] p = linha.split("\\|", -1);
        return new ObraPublica(Integer.parseInt(p[0]), p[1], p[2], p[3], p[4], Double.parseDouble(p[5]), p[6], p[7]);
    }

    @Override
    public String toString() { return nome; }

    /**
     * Igualdade por identificador (id). Essencial para que o RepositorioFicheiro
     * consiga localizar corretamente um registo ao editar ou remover, mesmo que os
     * objetos tenham sido lidos do ficheiro em momentos diferentes (instâncias distintas).
     */
    @Override
    public boolean equals(Object outro) {
        if (this == outro) return true;
        if (outro == null || getClass() != outro.getClass()) return false;
        ObraPublica outroObjeto = (ObraPublica) outro;
        return id == outroObjeto.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
