package core;

import model.LogAuditoria;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Auditoria {

    private static final RepositorioFicheiro<LogAuditoria> repo =
            new RepositorioFicheiro<>("auditoria.txt", LogAuditoria::paraLinha, LogAuditoria::fromLinha);

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void registar(String accao, String detalhes) {
        registar(accao, detalhes, "", "");
    }

    public static void registar(String accao, String detalhes, String antes, String depois) {
        String utilizador = Sessao.getInstancia().getUtilizadorActual() != null
                ? Sessao.getInstancia().getUtilizadorActual().getUsername()
                : "sistema";
        int id = repo.proximoId(LogAuditoria::getId);
        String dataHora = LocalDateTime.now().format(FORMATO);
        repo.adicionar(new LogAuditoria(id, utilizador, accao, dataHora, detalhes, gerarIpSimulado(utilizador), antes, depois));
    }

    public static RepositorioFicheiro<LogAuditoria> getRepo() {
        return repo;
    }

    private static String gerarIpSimulado(String utilizador) {
        int sufixo = Math.abs((utilizador == null ? "sistema" : utilizador).hashCode() % 200) + 20;
        return "192.168.10." + sufixo;
    }
}
