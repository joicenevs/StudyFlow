import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class QuadroStudyFlow {
    // Atributos privados conforme o diagrama UML
    private TarefaAcademica[] bancoGeralTarefas;
    private TarefaAcademica[] toDoListDiario;
    private int totalGeral;
    private int totalDiario;

    public QuadroStudyFlow() {
        this.bancoGeralTarefas = new TarefaAcademica[100];
        this.toDoListDiario = new TarefaAcademica[20];
        this.totalGeral = 0;
        this.totalDiario = 0;
    }


    public boolean adicionarTarefa(TarefaAcademica t) {
        if (t == null || totalGeral >= bancoGeralTarefas.length) {
            return false;
        }
        bancoGeralTarefas[totalGeral] = t;
        totalGeral++;
        return true;
    }

    public void montarToDoListDiario() {
        totalDiario = 0;

        for (int i = 0; i < totalGeral; i++) {
            TarefaAcademica t = bancoGeralTarefas[i];
            if (t.definirQuadrantePrioridade().startsWith("Q1") && totalDiario < toDoListDiario.length) {
                toDoListDiario[totalDiario] = t;
                totalDiario++;
            }
        }

        for (int i = 0; i < totalGeral; i++) {
            TarefaAcademica t = bancoGeralTarefas[i];
            boolean jaEstaNoQ1 = t.definirQuadrantePrioridade().startsWith("Q1");
            boolean ehQ2OuRecorrente = t.definirQuadrantePrioridade().startsWith("Q2")
                    || (t instanceof TarefaRecorrente);

            if (!jaEstaNoQ1 && ehQ2OuRecorrente && totalDiario < toDoListDiario.length) {
                toDoListDiario[totalDiario] = t;
                totalDiario++;
            }
        }
    }

    public String listarPorQuadrante(String quadrante) {
        StringBuilder sb = new StringBuilder();
        String filtro = quadrante.trim().toUpperCase();
        int encontradas = 0;

        for (int i = 0; i < totalGeral; i++) {
            TarefaAcademica t = bancoGeralTarefas[i];
            if (t.definirQuadrantePrioridade().toUpperCase().startsWith(filtro)) {
                sb.append("  - ").append(t.exibirResumo()).append("\n");
                encontradas++;
            }
        }

        if (encontradas == 0) {
            return "  (Nenhuma tarefa encontrada no quadrante " + filtro + ")\n";
        }
        return sb.toString();
    }

    public String concluirTarefaPorId(int id) {
        for (int i = 0; i < totalGeral; i++) {
            if (bancoGeralTarefas[i].getId() == id) {
                return bancoGeralTarefas[i].registrarConclusaoDiaria();
            }
        }
        return "Tarefa com ID #" + id + " não encontrada.";
    }
    public String excluirTarefaPorId(int id) {
        for (int i = 0; i < totalGeral; i++) {
            if (bancoGeralTarefas[i].getId() == id) {
                String tituloRemovido = bancoGeralTarefas[i].getTitulo();

                // Desloca os itens à direita uma casa para a esquerda
                for (int j = i; j < totalGeral - 1; j++) {
                    bancoGeralTarefas[j] = bancoGeralTarefas[j + 1];
                }
                bancoGeralTarefas[totalGeral - 1] = null;
                totalGeral--;

                montarToDoListDiario();
                return "Tarefa #" + id + " ('" + tituloRemovido + "') excluída com sucesso.";
            }
        }
        return "Tarefa com ID #" + id + " não encontrada.";
    }
    // Lê o template web/index.html e substitui os marcadores {{...}} pelos dados vivos
    public String gerarPaginaWebHTML() {
        montarToDoListDiario();

        Path caminhoTemplate = Path.of("web/index.html");
        String template;
        try {
            template = Files.readString(caminhoTemplate, StandardCharsets.UTF_8);
        } catch (IOException e) {
            return "<h1>Erro: arquivo web/index.html não encontrado</h1>"
                    + "<p>O Java procurou em: <code>" + caminhoTemplate.toAbsolutePath() + "</code></p>";
        }

        int totalConcluidas = 0;
        for (int i = 0; i < totalGeral; i++) {
            if (bancoGeralTarefas[i].isConcluidaHoje()) {
                totalConcluidas++;
            }
        }

        int minutosRestantesHoje = 0;
        for (int i = 0; i < totalDiario; i++) {
            if (!toDoListDiario[i].isConcluidaHoje()) {
                minutosRestantesHoje += toDoListDiario[i].getTempoEstimadoMinutos();
            }
        }

        return template
                .replace("{{TOTAL_GERAL}}", String.valueOf(totalGeral))
                .replace("{{TOTAL_DIARIO}}", String.valueOf(totalDiario))
                .replace("{{TOTAL_CONCLUIDAS}}", String.valueOf(totalConcluidas))
                .replace("{{MINUTOS_RESTANTES}}", String.valueOf(minutosRestantesHoje))
                .replace("{{TODO_LIST}}", gerarCardsToDoHTML())
                .replace("{{Q1}}", gerarCardsQuadranteHTML("Q1"))
                .replace("{{Q2}}", gerarCardsQuadranteHTML("Q2"))
                .replace("{{Q3}}", gerarCardsQuadranteHTML("Q3"))
                .replace("{{Q4}}", gerarCardsQuadranteHTML("Q4"));
    }

    private String gerarCardsToDoHTML() {
        if (totalDiario == 0) {
            return "<p class='vazio'>Nenhuma tarefa prioritária para hoje. Clique em '+ Nova Tarefa' para começar.</p>";
        }
        StringBuilder sb = new StringBuilder("<div class='todo-grid'>");
        for (int i = 0; i < totalDiario; i++) {
            sb.append(gerarCardTarefaHTML(toDoListDiario[i]));
        }
        sb.append("</div>");
        return sb.toString();
    }

    private String gerarCardsQuadranteHTML(String codigo) {
        StringBuilder sb = new StringBuilder();
        int qtd = 0;
        for (int i = 0; i < totalGeral; i++) {
            if (bancoGeralTarefas[i].definirQuadrantePrioridade().startsWith(codigo)) {
                sb.append(gerarCardTarefaHTML(bancoGeralTarefas[i]));
                qtd++;
            }
        }
        if (qtd == 0) {
            return "<p class='vazio'>Nenhuma tarefa neste quadrante.</p>";
        }
        return sb.toString();
    }

    private String gerarCardTarefaHTML(TarefaAcademica t) {
        String classeStatus = t.isConcluidaHoje() ? "card concluida" : "card";

        String tipoBadge;
        String detalhesExtra = "";
        if (t instanceof TarefaUnica) {
            TarefaUnica tu = (TarefaUnica) t;
            tipoBadge = "<span class='tag tag-tipo'>Única</span>";
            detalhesExtra = "<span class='tag'>Prazo: " + escaparHtml(tu.getDataLimite()) + " (" + tu.getDiasRestantes() + "d)</span>"
                    + "<span class='tag'>Peso: " + tu.getPesoNaNota() + "</span>";
        } else if (t instanceof TarefaRecorrente) {
            TarefaRecorrente tr = (TarefaRecorrente) t;
            tipoBadge = "<span class='tag tag-tipo'>Recorrente</span>";
            detalhesExtra = "<span class='tag'>Freq: " + escaparHtml(tr.getFrequenciaSemanal()) + "</span>"
                    + "<span class='tag tag-streak'>Sequência: " + tr.getSequenciaDiasAtuais() + " dias</span>";
        } else {
            tipoBadge = "<span class='tag'>Acadêmica</span>";
        }

        String tagTempo = (t.getTempoEstimadoMinutos() > 0)
                ? "<span class='tag'>" + t.getTempoEstimadoMinutos() + " min</span>"
                : "<span class='tag tag-sem-tempo'>Sem tempo definido</span>";

        String botaoConcluir;
        if (t.isConcluidaHoje()) {
            botaoConcluir = "<span class='badge-ok'>&#10003; Concluída hoje</span>";
        } else {
            botaoConcluir = "<form method='POST' action='/concluir' class='form-acao'>"
                    + "<input type='hidden' name='id' value='" + t.getId() + "'>"
                    + "<button type='submit' class='btn-concluir'>&#10003; Concluir</button>"
                    + "</form>";
        }

        String botaoExcluir = "<form method='POST' action='/excluir' class='form-acao' "
                + "onsubmit=\"return confirm('Deseja realmente excluir esta tarefa?');\">"
                + "<input type='hidden' name='id' value='" + t.getId() + "'>"
                + "<button type='submit' class='btn-excluir' title='Excluir tarefa'>Excluir</button>"
                + "</form>";

        return "<div class='" + classeStatus + "'>"
                + "<div class='card-topo'>"
                + "<div class='card-titulo'><span class='card-id'>#" + t.getId() + "</span> " + escaparHtml(t.getTitulo()) + "</div>"
                + tipoBadge
                + "</div>"
                + "<div class='tags'>"
                + "<span class='tag tag-disc'>" + escaparHtml(t.getDisciplina()) + "</span>"
                + tagTempo
                + detalhesExtra
                + "</div>"
                + "<div class='card-rodape'>"
                + "<span class='quadrante-texto'>" + escaparHtml(t.definirQuadrantePrioridade()) + "</span>"
                + "<div class='card-acoes'>" + botaoConcluir + botaoExcluir + "</div>"
                + "</div></div>";
    }

    private String escaparHtml(String texto) {
        if (texto == null) return "";
        return texto.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}