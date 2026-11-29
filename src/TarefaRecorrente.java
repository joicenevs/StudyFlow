public class TarefaRecorrente extends TarefaAcademica {
    private String frequenciaSemanal;
    private int sequenciaDiasAtuais;
    private int metaMinutosDiarios;

    public TarefaRecorrente (int id, String titulo, String disciplina, int tempoEstimadoMinutos,
                             boolean urgente, boolean importante,
                             String frequenciaSemanal, int sequenciaDiasAtuais, int metaMinutosDiarios) {

        super(id, titulo, disciplina, tempoEstimadoMinutos, urgente, importante);
        this.frequenciaSemanal = frequenciaSemanal;
        this.metaMinutosDiarios = metaMinutosDiarios;
        this.sequenciaDiasAtuais = sequenciaDiasAtuais;

    }


    public String getFrequenciaSemanal() {
        return frequenciaSemanal;
    }

    public void setFrequenciaSemanal(String frequenciaSemanal) {
        this.frequenciaSemanal = frequenciaSemanal;
    }

    public int getSequenciaDiasAtuais() {
        return sequenciaDiasAtuais;
    }

    public void setSequenciaDiasAtuais(int sequenciaDiasAtuais) {
        this.sequenciaDiasAtuais = sequenciaDiasAtuais;
    }

    public int getMetaMinutosDiarios() {
        return metaMinutosDiarios;
    }

    public void setMetaMinutosDiarios(int metaMinutosDiarios) {
        this.metaMinutosDiarios = metaMinutosDiarios;
    }

    @Override
    public String definirQuadrantePrioridade() {
        if (!isConcluidaHoje() && sequenciaDiasAtuais >= 3 && isImportante()) {
            return "Q2- Agendar (Manter sequeência de " + sequenciaDiasAtuais + " dias)";
        }
        return super.definirQuadrantePrioridade();
    }

    @Override
    public String registrarConclusaoDiaria(){
        if(!isConcluidaHoje()){
            setConcluidaHoje(true);
            this.sequenciaDiasAtuais++;
            return "Hábito '" + getTitulo() + "' cumprido (" + metaMinutosDiarios
                    + " min)! Sequência atual: " + sequenciaDiasAtuais + " dias.";
        }
        return "Hábito '" + getTitulo() + "' já foi concluído hoje. Sequência: "
                + sequenciaDiasAtuais + " dias.";
    }
}