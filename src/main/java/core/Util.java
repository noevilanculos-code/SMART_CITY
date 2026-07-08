package core;

public class Util {
    public static String limpar(String texto) {
        if (texto == null) return "";
        return texto.replace("|", "/").replace("\n", " ").trim();
    }

    public static String vazioSeNulo(String texto) {
        return texto == null ? "" : texto;
    }
}
