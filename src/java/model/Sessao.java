/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author garci
 */
public class Sessao {
    // valores possiveis de status e de progresso
    public static final String AGENDADA = "AGENDADA";
    public static final String REALIZADA = "REALIZADA";
    public static final String DESMARCADA = "DESMARCADA";
    public static final String VERDE = "VERDE";          // muito avanco
    public static final String AMARELO = "AMARELO";      // avanco limitado
    public static final String VERMELHO = "VERMELHO";    // merece atencao
    
    private String data_sessao;
    private String status = AGENDADA;

    private int idSessao;
    private int idPaciente;
    private int numero_sessao;
    private String observacao;
    private String progresso;
    private String tratamento_adicional;
    private String resposta_pos_atendimento;
    private String planejamento_prox_sessao;
    private double lucro;
    
    public void setIdSessao(int idSessao){
        this.idSessao = idSessao;
    }
    
    public int getIdSessao(){
        return idSessao;
    }
    
    public void setIdPaciente(int idPaciente){
        this.idPaciente = idPaciente;
    }
    
    public int getIdPaciente(){
        return idPaciente;
    }
    
    public void setNumeroSessao(int numero_sessao){
        this.numero_sessao = numero_sessao;
    }
    
    public int getNumeroSessao(){
        return numero_sessao;
    }
    
    public void setObservacao(String observacao){
        this.observacao = observacao;
    }
    
    public String getObservacao(){
       return observacao; 
    }
    
    public void setProgresso(String progresso){
        this.progresso = progresso;
    }
    
    public String getProgresso(){
       return progresso; 
    }
    
    public void setTratamentoAdicional(String tratamento_adicional){
        this.tratamento_adicional = tratamento_adicional;
    }
    
    public String getTratamentoAdicional(){
       return tratamento_adicional; 
    }
    
    public void setRespostaPosAtendimento(String resposta_pos_atendimento){
        this.resposta_pos_atendimento = resposta_pos_atendimento;
    }
    
    public String getRespostaPosAtendimento(){
       return resposta_pos_atendimento; 
    }
    
    public void setPlanejamentoProxSessao(String planejamento_prox_sessao){
        this.planejamento_prox_sessao = planejamento_prox_sessao;
    }
    
    public String getPlanejamentoProxSessao(){
       return planejamento_prox_sessao; 
    }
    
    public void setLucro(double lucro){
        this.lucro = lucro;
    }
    
    public double getLucro(){
        return lucro;
    }
    
    
    
    public void setDataSessao(String data_sessao){
        this.data_sessao = data_sessao;
    }
    
    public String getDataSessao(){
        return data_sessao;
    }
    
    public void setStatus(String status){
        this.status = status;
    }
    
    public String getStatus(){
        return status;
    }
}
