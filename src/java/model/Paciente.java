/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author garci
 */
public class Paciente {
    private int idPaciente;
    private int idUsuario;
    private String nome;
    private String CPF;
    private String data_nascimento;
    private String contato;
    private String cep;
    
    
    public void setIdPaciente(int idPaciente){
        this.idPaciente = idPaciente;
    }
    
    public int getIdPaciente(){
        return idPaciente;
    }
    
    public void setIdUsuario(int idUsuario){
        this.idUsuario = idUsuario;
    }
    
    public int getIdUsuario(){
        return idUsuario;
    }
    
    public void setNome(String nome){
        this.nome = nome;
    }
    
    public String getNome(){
        return nome;
    }
    
    
    public void setCpf(String CPF){
        this.CPF = CPF;
    }
    
    public String getCpf(){
        return CPF;
    }
    
    public void setDataNascimento(String data_nascimento){
        this.data_nascimento = data_nascimento;
    }
    
    public String getDataNascimento(){
        return data_nascimento;
    }
    
    public void setContato(String contato){
        this.contato = contato;
    }
    
    public String getContato(){
        return contato;
    }
    
    public void setCep(String cep){
        this.cep = cep;
    }
    
    public String getCep(){
        return cep;
    }
    
    
}
