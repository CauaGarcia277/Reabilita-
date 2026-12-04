/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author garci
 */

import java.util.ArrayList;
import java.util.List;

public class Ficha {
    private int idFicha;
    private int idPaciente;
    private String intolerancia;
    private String metodo_tratamento;
    private String queixa_principal;
    private String plano_terapeutico;
    private List<Exame_Complementar> listExame = new ArrayList<Exame_Complementar>();
    private List<CID> listCID = new ArrayList<CID>();
    
    public void setIdFicha(int idFicha){
        this.idFicha = idFicha;
    }
    
    public int getIdFicha(){
        return idFicha;
    }
    
    public void setIdPaciente(int idPaciente){
        this.idPaciente = idPaciente;
    }
    
    public int getIdPaciente(){
        return idPaciente;
    }
    
    public void setIntolerancia(String intolerancia){
        this.intolerancia = intolerancia;
    }
    
    public String getIntolerancia(){
        return intolerancia;
    }
    
    public void setMetodoTratamento(String metodo_tratamento){
        this.metodo_tratamento = metodo_tratamento;
    }
    
    public String getMetodoTratamento(){
        return metodo_tratamento;
    }
    
    public void setQueixaPrincipal(String queixa_principal){
        this.queixa_principal = queixa_principal;
    }
    
    public String getQueixaPrincipal(){
        return queixa_principal;
    }
    
    public void setPlanoTerapeutico(String plano_terapeutico){
        this.plano_terapeutico = plano_terapeutico;
    }
    
    public String getPlanoTerapeutico(){
        return plano_terapeutico;
    }
    
    /* Métodos adição, remoção e exibição dos itens das listas*/
    
    public void addListExame(Exame_Complementar exame){
        listExame.add(exame);
    }
    
    public void removeListExame(Exame_Complementar exame){
        listExame.remove(exame);
    }
    
    public List<Exame_Complementar> getListExame(){
        return listExame;
    }
    
    public List<CID> getListCID(){
        return listCID;
    }
    
    public void exibirExame(){
        for (Exame_Complementar e: listExame){
            System.out.println("idExame: " + e.getIdExame());
            System.out.println("Exame: " + e.getExame());
        }
    }
    
    public void addListCID(CID cid){
        listCID.add(cid);
    }
    
    public void removeListCID(CID cid){
        listCID.remove(cid);
    }
    
    public void exibirCID(){
        for (CID c: listCID){
            System.out.println("CID: " + c.getCID());
        }
    }
    
    
}
