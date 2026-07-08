package core;

import model.Notificacao;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Cria notificações automáticas para um cidadão específico (ex: quando o estado do seu pedido muda). */
public class Notificador {

    private static final RepositorioFicheiro<Notificacao> repo =
            new RepositorioFicheiro<>("notificacoes.txt", Notificacao::paraLinha, Notificacao::fromLinha);
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /** @param nomeCidadao o destinatário fica marcado com o nome exacto do cidadão (só ele e "TODOS" o veem). */
    public static void notificarCidadao(String nomeCidadao, String mensagem) {
        int id = repo.proximoId(Notificacao::getId);
        repo.adicionar(new Notificacao(id, nomeCidadao, mensagem, LocalDateTime.now().format(FORMATO), false));
    }
}
