public class TarefaAcademica {
    private int id;
    private String titulo;
    private String disciplina;
    private int tempoEstimadoMinutos;
    private boolean urgente;
    private boolean importante;
    private boolean concluidaHoje;

    public TarefaAcademica(int id, String titulo, String disciplina, int tempoEstimadoMinutos, boolean urgente, boolean importante) {
        this.id = id;
        this.titulo = titulo;
        this.disciplina = disciplina;
        this.tempoEstimadoMinutos = Math.max(0, tempoEstimadoMinutos);
        this.urgente = urgente;
        this.importante = importante;
        this.concluidaHoje = false;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDisciplina() {
        return disciplina;
    }

    public void setDisciplina(String disciplina) {
        this.disciplina = disciplina;
    }

    public int getTempoEstimadoMinutos() {
        return tempoEstimadoMinutos;
    }

    public void setTempoEstimadoMinutos(int tempoEstimadoMinutos) {
        this.tempoEstimadoMinutos = tempoEstimadoMinutos;
    }

    public boolean isUrgente() {
        return urgente;
    }

    public void setUrgente(boolean urgente) {
        this.urgente = urgente;
    }

    public boolean isImportante() {
        return importante;
    }

    public void setImportante(boolean importante) {
        this.importante = importante;
    }

    public boolean isConcluidaHoje() {
        return concluidaHoje;
    }

    public void setConcluidaHoje(boolean concluidaHoje) {
        this.concluidaHoje = concluidaHoje;
    }

    public String definirQuadrantePrioridade() {
        if (urgente && importante) {
            return"Q1 - Fazer Agora!";
        } else if (!urgente && importante){
            return "Q2 - Agendar";
        } else if (urgente && !importante) {
            return"Q3 Delegar/Reduzir";
        } else {
            return"Q4 - Eliminar/Adiar";
        }
    }


    public String registrarConclusaoDiaria() {
        this.concluidaHoje = true;
        return "Tarefa '" + titulo + "' marcada como concluída hoje.";
    }

    public String exibirResumo() {
        String status = concluidaHoje ? "[Concluída]" : "[Pendente]";
        String duracao = (tempoEstimadoMinutos > 0) ? (tempoEstimadoMinutos + " min") : "Sem tempo definido";
        return "#" + id + " " + status + " " + titulo + " (" + disciplina + ") - "
                + duracao + " | " + definirQuadrantePrioridade();
    }
}
