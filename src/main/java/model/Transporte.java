package model;

import core.Util;

public class Transporte {
    private int id;
    private String rota;
    private String motorista;
    private String matricula;
    private String horarioPartida;
    private int capacidade;

    public Transporte(int id, String rota, String motorista, String matricula, String horarioPartida, int capacidade) {
        this.id = id; this.rota = rota; this.motorista = motorista; this.matricula = matricula;
        this.horarioPartida = horarioPartida; this.capacidade = capacidade;
    }

    public int getId() { return id; }
    public String getRota() { return rota; }
    public String getMotorista() { return motorista; }
    public String getMatricula() { return matricula; }
    public String getHorarioPartida() { return horarioPartida; }
    public int getCapacidade() { return capacidade; }

    public String paraLinha() {
        return id + "|" + Util.limpar(rota) + "|" + Util.limpar(motorista) + "|" + Util.limpar(matricula) + "|"
                + Util.limpar(horarioPartida) + "|" + capacidade;
    }

    public static Transporte fromLinha(String linha) {
        String[] p = linha.split("\\|", -1);
        return new Transporte(Integer.parseInt(p[0]), p[1], p[2], p[3], p[4], Integer.parseInt(p[5]));
    }

    @Override
    public String toString() { return rota; }

    /**
     * Igualdade por identificador (id). Essencial para que o RepositorioFicheiro
     * consiga localizar corretamente um registo ao editar ou remover, mesmo que os
     * objetos tenham sido lidos do ficheiro em momentos diferentes (instâncias distintas).
     */
    @Override
    public boolean equals(Object outro) {
        if (this == outro) return true;
        if (outro == null || getClass() != outro.getClass()) return false;
        Transporte outroObjeto = (Transporte) outro;
        return id == outroObjeto.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
