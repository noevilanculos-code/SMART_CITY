package core;

/**
 * Inteligência Artificial de Triagem — SIMULADA. Não usa nenhum serviço de IA real;
 * aplica um conjunto de regras (palavras-chave) para sugerir o departamento e a prioridade
 * de uma reclamação, imitando o que uma IA de despacho automático faria.
 */
public class IATriagem {

    public static class Sugestao {
        public final String departamento;
        public final String prioridade;
        public Sugestao(String departamento, String prioridade) {
            this.departamento = departamento;
            this.prioridade = prioridade;
        }
    }

    // Pelo menos 10 regras de triagem simuladas (palavra-chave → departamento)
    private static final String[][] REGRAS = {
            {"buraco", "Obras Públicas"},
            {"estrada", "Obras Públicas"},
            {"asfalto", "Obras Públicas"},
            {"lixo", "Recolha de Lixo"},
            {"entulho", "Recolha de Lixo"},
            {"luz", "Iluminação Pública"},
            {"iluminação", "Iluminação Pública"},
            {"poste", "Iluminação Pública"},
            {"árvore", "Espaços Verdes"},
            {"jardim", "Espaços Verdes"},
            {"água", "Águas e Saneamento"},
            {"esgoto", "Águas e Saneamento"},
            {"transporte", "Transporte Urbano"},
            {"autocarro", "Transporte Urbano"},
            {"barulho", "Fiscalização Ambiental"},
            {"poluição", "Fiscalização Ambiental"},
            {"animal", "Fiscalização Sanitária"},
            {"trânsito", "Polícia Municipal"},
            {"estacionamento", "Polícia Municipal"},
    };

    // Palavras que sugerem prioridade Alta
    private static final String[] PALAVRAS_URGENTES = {
            "urgente", "perigo", "risco", "criança", "idoso", "grave", "bloqueia", "acidente", "fogo", "inundação"
    };

    public static Sugestao sugerir(String categoria, String descricao) {
        String textoCompleto = (categoria + " " + descricao).toLowerCase();

        String departamento = "Atendimento Geral";
        for (String[] regra : REGRAS) {
            if (textoCompleto.contains(regra[0])) {
                departamento = regra[1];
                break;
            }
        }

        String prioridade = "Média";
        for (String urgente : PALAVRAS_URGENTES) {
            if (textoCompleto.contains(urgente)) {
                prioridade = "Alta";
                break;
            }
        }

        return new Sugestao(departamento, prioridade);
    }
}
