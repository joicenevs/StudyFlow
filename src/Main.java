import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {


    // Contador compartilhado entre console e interface web
    private static int proximoId = 5;

    private static synchronized int gerarProximoId() {
        return proximoId++;
    }

    public static void main(String[] args) {
        QuadroStudyFlow quadro = new QuadroStudyFlow();

        quadro.adicionarTarefa(new TarefaUnica(
                1, "Entregar Projeto StudyFlow", "POO I", 120,
                true, true, "30/11/2026", 2, 4.0
        ));
        quadro.adicionarTarefa(new TarefaUnica(
                2, "Lista de Consultas SQL", "Banco de Dados I", 60,
                false, true, "05/12/2026", 7, 2.0
        ));
        quadro.adicionarTarefa(new TarefaRecorrente(
                3, "Resolver exercícios de Java", "POO I", 45,
                false, true, "Seg, Qua, Sex", 4, 45
        ));
        quadro.adicionarTarefa(new TarefaRecorrente(
                4, "Revisar slides de Complexidade", "Análise de Algoritmos", 30,
                true, false, "Ter, Qui", 1, 30
        ));

        quadro.montarToDoListDiario();

        iniciarServidorWeb(quadro);
        exibirMenuConsole(quadro);
    }

    public static void iniciarServidorWeb(QuadroStudyFlow quadro) {


        try {
            String portaEnv = System.getenv("PORT");
            int porta = (portaEnv != null && !portaEnv.isEmpty()) ? Integer.parseInt(portaEnv) : 8080;

            HttpServer servidor = HttpServer.create(new InetSocketAddress("0.0.0.0", porta), 0);
            // Rota principal: exibe a página HTML
            servidor.createContext("/", exchange -> {
                String paginaHtml = quadro.gerarPaginaWebHTML();
                byte[] bytes = paginaHtml.getBytes(StandardCharsets.UTF_8);

                exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
                exchange.sendResponseHeaders(200, bytes.length);

                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(bytes);
                }
            });

            // Rota para servir o arquivo CSS separado
            servidor.createContext("/style.css", exchange -> {
                Path caminhoCss = Path.of("web/style.css");
                if (Files.exists(caminhoCss)) {
                    byte[] bytes = Files.readAllBytes(caminhoCss);
                    exchange.getResponseHeaders().set("Content-Type", "text/css; charset=UTF-8");
                    exchange.sendResponseHeaders(200, bytes.length);
                    try (OutputStream os = exchange.getResponseBody()) {
                        os.write(bytes);
                    }
                } else {
                    exchange.sendResponseHeaders(404, -1);
                    exchange.close();
                }
            });

            // Rota para concluir tarefa pelo botão no card
            servidor.createContext("/concluir", exchange -> {
                if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                    String corpo = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                    Map<String, String> dados = lerDadosFormulario(corpo);
                    int id = parseIntSeguro(dados.get("id"), -1);

                    if (id != -1) {
                        String resultado = quadro.concluirTarefaPorId(id);
                        System.out.println("\n[Web] " + resultado);
                    }
                }
                // Redireciona de volta para a página principal (evita reenvio no F5)
                exchange.getResponseHeaders().set("Location", "/");
                exchange.sendResponseHeaders(303, -1);
                exchange.close();
            });

            // Rota para excluir tarefa pelo botão no card
            servidor.createContext("/excluir", exchange -> {
                if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                    String corpo = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                    Map<String, String> dados = lerDadosFormulario(corpo);
                    int id = parseIntSeguro(dados.get("id"), -1);

                    if (id != -1) {
                        String resultado = quadro.excluirTarefaPorId(id);
                        System.out.println("\n[Web] " + resultado);
                    }
                }
                exchange.getResponseHeaders().set("Location", "/");
                exchange.sendResponseHeaders(303, -1);
                exchange.close();
            });

            // Rota para cadastrar nova tarefa pelo modal web
            servidor.createContext("/adicionar", exchange -> {
                if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                    String corpo = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                    Map<String, String> dados = lerDadosFormulario(corpo);

                    String tipo = dados.getOrDefault("tipo", "unica");
                    String titulo = dados.getOrDefault("titulo", "Sem título").trim();
                    String disciplina = dados.getOrDefault("disciplina", "Geral").trim();
                    String tempoTexto = dados.getOrDefault("tempo", "").trim();
                    int tempo = tempoTexto.isEmpty() ? 0 : Math.max(0, parseIntSeguro(tempoTexto, 0));
                    boolean urgente = dados.containsKey("urgente");
                    boolean importante = dados.containsKey("importante");

                    int novoId = gerarProximoId();
                    TarefaAcademica novaTarefa;

                    if ("recorrente".equalsIgnoreCase(tipo)) {
                        String frequencia = dados.getOrDefault("frequenciaSemanal", "Diária").trim();
                        if (frequencia.isEmpty()) frequencia = "Diária";
                        int sequencia = parseIntSeguro(dados.get("sequenciaDiasAtuais"), 0);
                        String metaTexto = dados.getOrDefault("metaMinutosDiarios", "").trim();
                        int meta = metaTexto.isEmpty() ? tempo : Math.max(0, parseIntSeguro(metaTexto, tempo));

                        novaTarefa = new TarefaRecorrente(
                                novoId, titulo, disciplina, tempo, urgente, importante,
                                frequencia, sequencia, meta
                        );
                    } else {
                        String dataLimite = formatarDataBr(dados.getOrDefault("dataLimite", ""));
                        double peso = parseDoubleSeguro(dados.get("pesoNaNota"), 1.0);

                        novaTarefa = new TarefaUnica(
                                novoId, titulo, disciplina, tempo, urgente, importante,
                                dataLimite, peso
                        );
                    }

                    quadro.adicionarTarefa(novaTarefa);
                    System.out.println("\n[Web] Nova tarefa cadastrada: " + novaTarefa.exibirResumo());
                }

                exchange.getResponseHeaders().set("Location", "/");
                exchange.sendResponseHeaders(303, -1);
                exchange.close();
            });

            servidor.start();
            System.out.println("==========================================");
            System.out.println("Servidor Web StudyFlow ativo!");
            System.out.println("Acesse no navegador: http://localhost:8080");
            System.out.println("==========================================\n");
        } catch (IOException e) {
            System.out.println("Erro ao iniciar o servidor web na porta 8080: " + e.getMessage());
        }
    }

    public static void exibirMenuConsole(QuadroStudyFlow quadro) {
        Scanner scanner = new Scanner(System.in);
        int opcao = -1;

        while (opcao != 0) {
            System.out.println("\n--- MENU STUDYFLOW ---");
            System.out.println("1 - Cadastrar Tarefa Única (Prova/Trabalho)");
            System.out.println("2 - Cadastrar Tarefa Recorrente (Hábito)");
            System.out.println("3 - Listar tarefas por Quadrante (Q1 a Q4)");
            System.out.println("4 - Atualizar To-Do List Diário");
            System.out.println("5 - Concluir tarefa por ID");
            System.out.println("0 - Sair");
            System.out.print("Escolha uma opção: ");

            try {
                opcao = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Digite apenas o número da opção.");
                continue;
            }

            switch (opcao) {
                case 1 -> {
                    try {
                        System.out.print("Título: ");
                        String titulo = scanner.nextLine();
                        System.out.print("Disciplina: ");
                        String disciplina = scanner.nextLine();
                        System.out.print("Tempo estimado em minutos (opcional - Enter para pular): ");
                        String tempoTexto = scanner.nextLine().trim();
                        int tempo = tempoTexto.isEmpty() ? 0 : Math.max(0, Integer.parseInt(tempoTexto));
                        System.out.print("É urgente? (s/n): ");
                        boolean urgente = scanner.nextLine().trim().equalsIgnoreCase("s");
                        System.out.print("É importante? (s/n): ");
                        boolean importante = scanner.nextLine().trim().equalsIgnoreCase("s");
                        System.out.print("Data limite (ex: 30/11/2026): ");
                        System.out.print("Data limite (dd/MM/yyyy, ex: 30/11/2026): ");
                        String dataLimite = scanner.nextLine();
                        System.out.print("Peso na nota (ex: 2.5): ");
                        double peso = Double.parseDouble(scanner.nextLine().trim().replace(",", "."));

                        int id = gerarProximoId();
                        TarefaUnica nova = new TarefaUnica(
                                id, titulo, disciplina, tempo, urgente, importante,
                                dataLimite, peso
                        );
                        if (quadro.adicionarTarefa(nova)) {
                            System.out.println("Tarefa Única #" + id + " cadastrada! Atualize o navegador (F5).");
                        } else {
                            System.out.println("Limite do vetor de tarefas atingido.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Erro: você digitou texto onde era esperado um número. Tente novamente.");
                    }
                }
                case 2 -> {
                    try {
                        System.out.print("Título do hábito: ");
                        String titulo = scanner.nextLine();
                        System.out.print("Disciplina: ");
                        String disciplina = scanner.nextLine();
                        System.out.print("Tempo estimado em minutos (opcional - Enter para pular): ");
                        String tempoTexto = scanner.nextLine().trim();
                        int tempo = tempoTexto.isEmpty() ? 0 : Math.max(0, Integer.parseInt(tempoTexto));
                        System.out.print("É urgente? (s/n): ");
                        boolean urgente = scanner.nextLine().trim().equalsIgnoreCase("s");
                        System.out.print("É importante? (s/n): ");
                        boolean importante = scanner.nextLine().trim().equalsIgnoreCase("s");
                        System.out.print("Frequência semanal (ex: Seg, Qua, Sex): ");
                        String frequencia = scanner.nextLine();
                        System.out.print("Sequência atual de dias: ");
                        int sequencia = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Meta de minutos diários: ");
                        int meta = Integer.parseInt(scanner.nextLine().trim());

                        int id = gerarProximoId();
                        TarefaRecorrente nova = new TarefaRecorrente(
                                id, titulo, disciplina, tempo, urgente, importante,
                                frequencia, sequencia, meta
                        );

                        if (quadro.adicionarTarefa(nova)) {
                            System.out.println("Tarefa Recorrente #" + id + " cadastrada! Atualize o navegador (F5).");
                        } else {
                            System.out.println("Limite do vetor de tarefas atingido.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Erro: você digitou texto onde era esperado um número. Tente novamente.");
                    }
                }
                case 3 -> {
                    System.out.print("Digite o quadrante (Q1, Q2, Q3 ou Q4): ");
                    String q = scanner.nextLine();
                    System.out.println("\n--- Tarefas em " + q.toUpperCase() + " ---");
                    System.out.print(quadro.listarPorQuadrante(q));
                }
                case 4 -> {
                    quadro.montarToDoListDiario();
                    System.out.println("To-Do List Diário atualizado! Recarregue http://localhost:8080 para ver.");
                }
                case 5 -> {
                    try {
                        System.out.print("Digite o ID da tarefa a concluir: ");
                        int id = Integer.parseInt(scanner.nextLine().trim());
                        System.out.println(quadro.concluirTarefaPorId(id));
                    } catch (NumberFormatException e) {
                        System.out.println("ID inválido. Digite apenas números.");
                    }
                }
                case 6 -> {
                    try {
                        System.out.print("Digite o ID da tarefa a excluir: ");
                        int id = Integer.parseInt(scanner.nextLine().trim());
                        System.out.println(quadro.excluirTarefaPorId(id));
                    } catch (NumberFormatException e) {
                        System.out.println("ID inválido. Digite apenas números.");
                    }
                }
                case 0 -> {
                    System.out.println("Encerrando o StudyFlow...");
                    scanner.close();
                    System.exit(0);
                }
                default -> System.out.println("Opção inválida.");
            }
        }
    }

    // --- Métodos auxiliares para decodificar formulários HTTP ---

    private static Map<String, String> lerDadosFormulario(String corpo) {
        Map<String, String> mapa = new HashMap<>();
        if (corpo == null || corpo.isEmpty()) return mapa;

        String[] pares = corpo.split("&");
        for (String par : pares) {
            String[] partes = par.split("=", 2);
            String chave = URLDecoder.decode(partes[0], StandardCharsets.UTF_8);
            String valor = partes.length > 1 ? URLDecoder.decode(partes[1], StandardCharsets.UTF_8) : "";
            mapa.put(chave, valor);
        }
        return mapa;
    }

    private static int parseIntSeguro(String valor, int padrao) {
        try {
            return Integer.parseInt(valor.trim());
        } catch (Exception e) {
            return padrao;
        }
    }

    private static double parseDoubleSeguro(String valor, double padrao) {
        try {
            return Double.parseDouble(valor.trim().replace(",", "."));
        } catch (Exception e) {
            return padrao;
        }
    }

    // Converte "2026-11-30" (padrão do input type="date") para "30/11/2026"
    private static String formatarDataBr(String data) {
        if (data == null || data.trim().isEmpty()) return "Sem data";
        String[] partes = data.split("-");
        if (partes.length == 3) {
            return partes[2] + "/" + partes[1] + "/" + partes[0];
        }
        return data;
    }
}