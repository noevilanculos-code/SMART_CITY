package model;

import core.Util;

/** Veículo da frota municipal, com posição GPS SIMULADA (não é rastreamento real). */
public class Veiculo {
    private int id;
    private String matricula;
    private String tipo;        // Camião de Lixo, Ambulância, Viatura Policial, Camioneta de Manutenção
    private String motorista;
    private double latitude;
    private double longitude;
    private String estado;      // Em Serviço, Parado, Em Manutenção

    public Veiculo(int id, String matricula, String tipo, String motorista, double latitude, double longitude, String estado) {
        this.id = id; this.matricula = matricula; this.tipo = tipo; this.motorista = motorista;
        this.latitude = latitude; this.longitude = longitude; this.estado = estado;
    }

    public int getId() { return id; }
    public String getMatricula() { return matricula; }
    public String getTipo() { return tipo; }
    public String getMotorista() { return motorista; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public String getEstado() { return estado; }

    public String paraLinha() {
        return id + "|" + Util.limpar(matricula) + "|" + Util.limpar(tipo) + "|" + Util.limpar(motorista) + "|"
                + latitude + "|" + longitude + "|" + Util.limpar(estado);
    }

    public static Veiculo fromLinha(String linha) {
        String[] p = linha.split("\\|", -1);
        return new Veiculo(Integer.parseInt(p[0]), p[1], p[2], p[3], Double.parseDouble(p[4]), Double.parseDouble(p[5]), p[6]);
    }

    @Override
    public boolean equals(Object outro) {
        if (this == outro) return true;
        if (outro == null || getClass() != outro.getClass()) return false;
        return id == ((Veiculo) outro).id;
    }

    @Override
    public int hashCode() { return Integer.hashCode(id); }
}
