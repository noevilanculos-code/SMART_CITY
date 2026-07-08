package core;

import model.Comentario;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/** Comentários internos entre departamentos, associados a um registo específico. */
public class Comentarios {

    private static final RepositorioFicheiro<Comentario> repo =
            new RepositorioFicheiro<>("comentarios.txt", Comentario::paraLinha, Comentario::fromLinha);
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void adicionar(String tipoRegisto, int idRegisto, String texto) {
        String autor = Sessao.getInstancia().getUtilizadorActual() != null
                ? Sessao.getInstancia().getUtilizadorActual().getUsername() : "sistema";
        int id = repo.proximoId(Comentario::getId);
        repo.adicionar(new Comentario(id, tipoRegisto, idRegisto, autor, texto, LocalDateTime.now().format(FORMATO)));
    }

    public static List<Comentario> consultar(String tipoRegisto, int idRegisto) {
        return repo.listarTodos().stream()
                .filter(c -> c.getTipoRegisto().equals(tipoRegisto) && c.getIdRegisto() == idRegisto)
                .collect(Collectors.toList());
    }
}
