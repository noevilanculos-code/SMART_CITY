package core;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ExportadorRelatorios {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    public static Path exportarCsv(String nomeBase, List<String[]> linhas) {
        try {
            Path pasta = prepararPasta();
            Path ficheiro = pasta.resolve(nomeBase + "_" + LocalDateTime.now().format(FORMATO) + ".csv");
            List<String> texto = linhas.stream()
                    .map(linha -> String.join(",", java.util.Arrays.stream(linha).map(ExportadorRelatorios::csv).toArray(String[]::new)))
                    .toList();
            Files.write(ficheiro, texto, StandardCharsets.UTF_8);
            return ficheiro;
        } catch (IOException e) {
            throw new RuntimeException("Erro ao exportar CSV", e);
        }
    }

    public static Path exportarPdfSimples(String nomeBase, String titulo, List<String> linhas) {
        try {
            Path pasta = prepararPasta();
            Path ficheiro = pasta.resolve(nomeBase + "_" + LocalDateTime.now().format(FORMATO) + ".pdf");
            String conteudo = construirPdf(titulo, linhas);
            Files.writeString(ficheiro, conteudo, StandardCharsets.ISO_8859_1);
            return ficheiro;
        } catch (IOException e) {
            throw new RuntimeException("Erro ao exportar PDF", e);
        }
    }

    private static Path prepararPasta() throws IOException {
        Path pasta = Paths.get("relatorios");
        Files.createDirectories(pasta);
        return pasta;
    }

    private static String csv(String valor) {
        if (valor == null) return "";
        return "\"" + valor.replace("\"", "\"\"").replace("\n", " ") + "\"";
    }

    private static String construirPdf(String titulo, List<String> linhas) {
        StringBuilder texto = new StringBuilder();
        texto.append("BT\n/F1 16 Tf\n50 790 Td\n(").append(pdf(titulo)).append(") Tj\n");
        texto.append("/F1 10 Tf\n0 -24 Td\n(Gerado em: ")
                .append(pdf(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))))
                .append(") Tj\n");
        int contador = 0;
        for (String linha : linhas) {
            contador++;
            if (contador > 42) break;
            texto.append("0 -16 Td\n(").append(pdf(linha)).append(") Tj\n");
        }
        texto.append("ET");

        String stream = texto.toString();
        String obj1 = "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n";
        String obj2 = "2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n";
        String obj3 = "3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >>\nendobj\n";
        String obj4 = "4 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>\nendobj\n";
        String obj5 = "5 0 obj\n<< /Length " + stream.length() + " >>\nstream\n" + stream + "\nendstream\nendobj\n";

        String[] objs = {obj1, obj2, obj3, obj4, obj5};
        StringBuilder pdf = new StringBuilder("%PDF-1.4\n");
        int[] offsets = new int[objs.length + 1];
        for (int i = 0; i < objs.length; i++) {
            offsets[i + 1] = pdf.length();
            pdf.append(objs[i]);
        }
        int xref = pdf.length();
        pdf.append("xref\n0 6\n0000000000 65535 f \n");
        for (int i = 1; i <= objs.length; i++) {
            pdf.append(String.format("%010d 00000 n \n", offsets[i]));
        }
        pdf.append("trailer\n<< /Size 6 /Root 1 0 R >>\nstartxref\n").append(xref).append("\n%%EOF");
        return pdf.toString();
    }

    private static String pdf(String valor) {
        if (valor == null) return "";
        return valor.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)")
                .replace("\r", " ").replace("\n", " ");
    }
}
