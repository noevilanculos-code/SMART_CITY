package core;

import model.HistoricoEstado;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/** Regista e consulta a linha do tempo (mudanças de estado) de reclamações, licenças, etc. */
public class Historico {

    private static final RepositorioFicheiro<HistoricoEstado> repo =
            new RepositorioFicheiro<>("historico.txt", HistoricoEstado::paraLinha, HistoricoEstado::fromLinha);
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void registar(String tipoRegisto, int idRegisto, String estadoAnterior, String estadoNovo) {
        String utilizador = Sessao.getInstancia().getUtilizadorActual() != null
                ? Sessao.getInstancia().getUtilizadorActual().getUsername() : "sistema";
        int id = repo.proximoId(HistoricoEstado::getId);
        repo.adicionar(new HistoricoEstado(id, tipoRegisto, idRegisto, estadoAnterior, estadoNovo,
                LocalDateTime.now().format(FORMATO), utilizador));
    }

    public static List<HistoricoEstado> consultar(String tipoRegisto, int idRegisto) {
        return repo.listarTodos().stream()
                .filter(h -> h.getTipoRegisto().equals(tipoRegisto) && h.getIdRegisto() == idRegisto)
                .collect(Collectors.toList());
    }
}
