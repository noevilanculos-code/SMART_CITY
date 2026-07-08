package model;

import core.Util;
import java.security.MessageDigest;

public class Utilizador {
    private int id;
    private String nome;
    private String username;
    private String senhaHash;
    private Perfil perfil;
    private boolean activo;

    public Utilizador(int id, String nome, String username, String senhaHash, Perfil perfil, boolean activo) {
        this.id = id;
        this.nome = nome;
        this.username = username;
        this.senhaHash = senhaHash;
        this.perfil = perfil;
        this.activo = activo;
    }

    public static String gerarHash(String senhaTextoSimples) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(senhaTextoSimples.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public boolean verificarSenha(String senhaTextoSimples) {
        return senhaHash.equals(gerarHash(senhaTextoSimples));
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getUsername() { return username; }
    public String getSenhaHash() { return senhaHash; }
    public Perfil getPerfil() { return perfil; }
    public boolean isActivo() { return activo; }

    public void setNome(String nome) { this.nome = nome; }
    public void setSenhaHash(String senhaHash) { this.senhaHash = senhaHash; }
    public void setPerfil(Perfil perfil) { this.perfil = perfil; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public String paraLinha() {
        return id + "|" + Util.limpar(nome) + "|" + Util.limpar(username) + "|" + senhaHash + "|" + perfil + "|" + activo;
    }

    public static Utilizador fromLinha(String linha) {
        String[] p = linha.split("\\|", -1);
        return new Utilizador(Integer.parseInt(p[0]), p[1], p[2], p[3], Perfil.deTexto(p[4]), Boolean.parseBoolean(p[5]));
    }

    @Override
    public String toString() { return nome + " (" + username + ")"; }

    /**
     * Igualdade por identificador (id). Essencial para que o RepositorioFicheiro
     * consiga localizar corretamente um registo ao editar ou remover, mesmo que os
     * objetos tenham sido lidos do ficheiro em momentos diferentes (instâncias distintas).
     */
    @Override
    public boolean equals(Object outro) {
        if (this == outro) return true;
        if (outro == null || getClass() != outro.getClass()) return false;
        Utilizador outroObjeto = (Utilizador) outro;
        return id == outroObjeto.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
