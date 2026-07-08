package model;

public enum Perfil {
    ADMIN,
    FUNCIONARIO,
    CIDADAO;

    public static Perfil deTexto(String texto) {
        try {
            return Perfil.valueOf(texto.trim().toUpperCase());
        } catch (Exception e) {
            return FUNCIONARIO;
        }
    }
}
