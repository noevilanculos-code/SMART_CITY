package core;

import model.Perfil;
import model.Utilizador;

public class Sessao {
    private static Sessao instancia;
    private Utilizador utilizadorActual;

    private Sessao() { }

    public static Sessao getInstancia() {
        if (instancia == null) {
            instancia = new Sessao();
        }
        return instancia;
    }

    public void iniciarSessao(Utilizador utilizador) {
        this.utilizadorActual = utilizador;
    }

    public void terminarSessao() {
        this.utilizadorActual = null;
    }

    public Utilizador getUtilizadorActual() {
        return utilizadorActual;
    }

    public boolean isAdmin() {
        return utilizadorActual != null && utilizadorActual.getPerfil() == Perfil.ADMIN;
    }
}
