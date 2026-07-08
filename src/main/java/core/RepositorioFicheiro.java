package core;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;

public class RepositorioFicheiro<T> {

    private final Path caminho;
    private final Function<T, String> paraLinha;
    private final Function<String, T> paraObjeto;

    public RepositorioFicheiro(String nomeFicheiro, Function<T, String> paraLinha, Function<String, T> paraObjeto) {
        this.caminho = Paths.get("dados", nomeFicheiro);
        this.paraLinha = paraLinha;
        this.paraObjeto = paraObjeto;
        try {
            Files.createDirectories(caminho.getParent());
            if (!Files.exists(caminho)) {
                Files.createFile(caminho);
            }
        } catch (IOException e) {
            throw new RuntimeException("Não foi possível preparar o ficheiro: " + caminho, e);
        }
    }

    public List<T> listarTodos() {
        try {
            List<String> linhas = Files.readAllLines(caminho);
            List<T> lista = new ArrayList<>();
            for (String linha : linhas) {
                if (linha != null && !linha.isBlank()) {
                    lista.add(paraObjeto.apply(linha));
                }
            }
            return lista;
        } catch (IOException e) {
            throw new RuntimeException("Erro ao ler ficheiro: " + caminho, e);
        }
    }

    public void guardarTodos(List<T> lista) {
        try {
            List<String> linhas = lista.stream().map(paraLinha).collect(Collectors.toList());
            Files.write(caminho, linhas);
        } catch (IOException e) {
            throw new RuntimeException("Erro ao gravar ficheiro: " + caminho, e);
        }
    }

    public void adicionar(T item) {
        List<T> lista = listarTodos();
        lista.add(item);
        guardarTodos(lista);
    }

    public void actualizar(T itemAntigo, T itemNovo) {
        List<T> lista = listarTodos();
        int indice = lista.indexOf(itemAntigo);
        if (indice >= 0) {
            lista.set(indice, itemNovo);
            guardarTodos(lista);
        }
    }

    public void remover(T item) {
        List<T> lista = listarTodos();
        lista.remove(item);
        guardarTodos(lista);
    }

    public int proximoId(ToIntFunction<T> extractorId) {
        return listarTodos().stream().mapToInt(extractorId).max().orElse(0) + 1;
    }
}
