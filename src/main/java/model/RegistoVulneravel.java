package model;

import core.Util;

public class RegistoVulneravel {
    private int id;
    private String cidadaoNome;
    private String morada;
    private String contactoEmergencia;
    private String condicao;
    private String preferenciaAtendimento;
    private String ultimaInteracao;
    private boolean consumoServicos24h;
    private String estadoBemEstar;
    private String observacoes;

    public RegistoVulneravel(int id, String cidadaoNome, String morada, String contactoEmergencia, String condicao,
                             String preferenciaAtendimento, String ultimaInteracao, boolean consumoServicos24h,
                             String estadoBemEstar, String observacoes) {
        this.id = id;
        this.cidadaoNome = cidadaoNome;
        this.morada = morada;
        this.contactoEmergencia = contactoEmergencia;
        this.condicao = condicao;
        this.preferenciaAtendimento = preferenciaAtendimento;
        this.ultimaInteracao = ultimaInteracao;
        this.consumoServicos24h = consumoServicos24h;
        this.estadoBemEstar = estadoBemEstar;
        this.observacoes = observacoes == null ? "" : observacoes;
    }

    public int getId() { return id; }
    public String getCidadaoNome() { return cidadaoNome; }
    public String getMorada() { return morada; }
    public String getContactoEmergencia() { return contactoEmergencia; }
    public String getCondicao() { return condicao; }
    public String getPreferenciaAtendimento() { return preferenciaAtendimento; }
    public String getUltimaInteracao() { return ultimaInteracao; }
    public boolean isConsumoServicos24h() { return consumoServicos24h; }
    public String getEstadoBemEstar() { return estadoBemEstar; }
    public String getObservacoes() { return observacoes; }

    public String paraLinha() {
        return id + "|" + Util.limpar(cidadaoNome) + "|" + Util.limpar(morada) + "|"
                + Util.limpar(contactoEmergencia) + "|" + Util.limpar(condicao) + "|"
                + Util.limpar(preferenciaAtendimento) + "|" + Util.limpar(ultimaInteracao) + "|"
                + consumoServicos24h + "|" + Util.limpar(estadoBemEstar) + "|" + Util.limpar(observacoes);
    }

    public static RegistoVulneravel fromLinha(String linha) {
        String[] p = linha.split("\\|", -1);
        return new RegistoVulneravel(Integer.parseInt(p[0]), p[1], p[2], p[3], p[4], p[5], p[6],
                Boolean.parseBoolean(p[7]), p[8], p.length > 9 ? p[9] : "");
    }

    @Override
    public String toString() {
        return cidadaoNome + " - " + estadoBemEstar;
    }

    @Override
    public boolean equals(Object outro) {
        if (this == outro) return true;
        if (outro == null || getClass() != outro.getClass()) return false;
        return id == ((RegistoVulneravel) outro).id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
