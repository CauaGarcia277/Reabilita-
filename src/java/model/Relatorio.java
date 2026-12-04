package model;


public class Relatorio {
    private int idUsuario;            
    private String mes;               // formato yyyy-MM, ex.: 2026-11
    private double lucro;
    private int sessoesRealizadas;
    private int sessoesDesmarcadas;
    private int pacientesAtendidos;
    private int pacientesDesmarcaram;
    private int progressoVerde;       
    private int progressoAmarelo;     
    private int progressoVermelho;    

    public void setIdUsuario(int idUsuario) { 
        this.idUsuario = idUsuario;
    }
    
    public int getIdUsuario() {
        return idUsuario;
    }
    
    public void setMes(String mes) { 
        this.mes = mes; 
    }
    
    public String getMes() { 
        return mes; 
    }
    
    public void setLucro(double lucro) { 
        this.lucro = lucro; 
    }
    
    public double getLucro() {
        return lucro; 
    }
    
    public void setSessoesRealizadas(int sessoesRealizadas) { 
        this.sessoesRealizadas = sessoesRealizadas; 
    }
    
    public int getSessoesRealizadas() { 
        return sessoesRealizadas; 
    }
    
    public void setSessoesDesmarcadas(int sessoesDesmarcadas) {
        this.sessoesDesmarcadas = sessoesDesmarcadas; 
    }
    
    public int getSessoesDesmarcadas() {
        return sessoesDesmarcadas; 
    }
    
    public void setPacientesAtendidos(int pacientesAtendidos) { 
        this.pacientesAtendidos = pacientesAtendidos; 
    }
    
    public int getPacientesAtendidos() { 
        return pacientesAtendidos; 
    }
    
    public void setPacientesDesmarcaram(int pacientesDesmarcaram) { 
        this.pacientesDesmarcaram = pacientesDesmarcaram; 
    }
    
    public int getPacientesDesmarcaram() { 
        return pacientesDesmarcaram; 
    }
    
    public void setProgressoVerde(int progressoVerde) { 
        this.progressoVerde = progressoVerde;
    }
    public int getProgressoVerde() { 
        return progressoVerde;
    }
    
    public void setProgressoAmarelo(int progressoAmarelo) { 
        this.progressoAmarelo = progressoAmarelo; 
    }
    public int getProgressoAmarelo() { 
        return progressoAmarelo; 
    }
    public void setProgressoVermelho(int progressoVermelho) { 
        this.progressoVermelho = progressoVermelho; 
    }
    
    public int getProgressoVermelho() {
        return progressoVermelho;
    }
}
