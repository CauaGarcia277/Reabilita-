package model;

// Linha da lista de pacientes: o paciente + quantas sessoes ja realizou + a ultima evolucao (nao e tabela do banco)
public class PacienteResumo {
    private Paciente paciente;
    private int sessoesRealizadas;
    private String ultimoProgresso;     // VERDE, AMARELO, VERMELHO ou null

    public void setPaciente(Paciente paciente) { 
        this.paciente = paciente; 
    }
    public Paciente getPaciente() { 
        return paciente;
    }
    public void setSessoesRealizadas(int sessoesRealizadas) {
        this.sessoesRealizadas = sessoesRealizadas; 
    }
    public int getSessoesRealizadas() { 
        return sessoesRealizadas; 
    }
    public void setUltimoProgresso(String ultimoProgresso) { 
        this.ultimoProgresso = ultimoProgresso; 
    }
    public String getUltimoProgresso() { 
        return ultimoProgresso; 
    }
}
