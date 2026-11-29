import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

public class TarefaUnica extends TarefaAcademica {
    private String dataLimite;
    private int diasRestantes;
    private double pesoNaNota;

    // Construtor principal (mantém os 9 parâmetros do diagrama UML)
    public TarefaUnica(int id, String titulo, String disciplina, int tempoEstimadoMinutos,
                       boolean urgente, boolean importante,
                       String dataLimite, int diasRestantes, double pesoNaNota) {
        super(id, titulo, disciplina, tempoEstimadoMinutos, urgente, importante);
        this.dataLimite = dataLimite;
        this.diasRestantes = calcularDiasRestantes(dataLimite, diasRestantes);
        this.pesoNaNota = pesoNaNota;
    }

    // Sobrecarga de construtor: calcula diasRestantes automaticamente pela dataLimite
    public TarefaUnica(int id, String titulo, String disciplina, int tempoEstimadoMinutos,
                       boolean urgente, boolean importante,
                       String dataLimite, double pesoNaNota) {
        this(id, titulo, disciplina, tempoEstimadoMinutos, urgente, importante, dataLimite, 0, pesoNaNota);
    }

    // Calcula a diferença em dias entre hoje e a dataLimite (aceita dd/MM/yyyy ou yyyy-MM-dd)
    private int calcularDiasRestantes(String dataTexto, int valorPadrao) {
        if (dataTexto == null || dataTexto.trim().isEmpty()) {
            return valorPadrao;
        }
        String limpa = dataTexto.trim();
        LocalDate hoje = LocalDate.now();

        try {
            DateTimeFormatter formatoBr = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            LocalDate dataPrazo = LocalDate.parse(limpa, formatoBr);
            return (int) ChronoUnit.DAYS.between(hoje, dataPrazo);
        } catch (DateTimeParseException e1) {
            try {
                // Caso a data venha no formato ISO (yyyy-MM-dd) direto do HTML
                LocalDate dataPrazo = LocalDate.parse(limpa);
                return (int) ChronoUnit.DAYS.between(hoje, dataPrazo);
            } catch (DateTimeParseException e2) {
                return valorPadrao;
            }
        }
    }

    public String getDataLimite() {
        return dataLimite;
    }

    public void setDataLimite(String dataLimite) {
        this.dataLimite = dataLimite;
        // Recalcula automaticamente se a data de entrega for alterada
        this.diasRestantes = calcularDiasRestantes(dataLimite, this.diasRestantes);
    }

    public int getDiasRestantes() {
        return diasRestantes;
    }

    public void setDiasRestantes(int dias) {
        this.diasRestantes = dias;
    }

    public double getPesoNaNota() {
        return pesoNaNota;
    }

    public void setPesoNaNota(double pesoNaNota) {
        this.pesoNaNota = pesoNaNota;
    }


    @Override
    public String definirQuadrantePrioridade() {
        if (diasRestantes < 0) {
            return "Q1 - Fazer Agora (Atrasada há " + Math.abs(diasRestantes) + "d)";
        } else if (diasRestantes == 0) {
            return "Q1 - Fazer Agora (Entrega Hoje!)";
        } else if (diasRestantes <= 2) {
            return "Q1 - Fazer Agora (Prazo Crítico: " + diasRestantes + "d)";
        }
        return super.definirQuadrantePrioridade();
    }

    @Override
    public String registrarConclusaoDiaria() {
        setConcluidaHoje(true);
        return "Entrega única '" + getTitulo() + "' (peso " + pesoNaNota
                + ", prazo " + dataLimite + ") concluída!";
    }
}