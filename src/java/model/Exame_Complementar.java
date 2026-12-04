/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author garci
 */
public class Exame_Complementar{
    private int idExame;
    private int idFicha;
    private String exame;
    
    public void setIdExame(int idExame){
        this.idExame = idExame;
    }
    
    public int getIdExame(){
        return idExame;
    }
    
    public void setIdFicha(int idFicha){
        this.idFicha = idFicha;
    }
    
    public int getIdFicha(){
        return idFicha;
    }
    
    public void setExame(String exame){
        this.exame = exame;
    }
    
    public String getExame(){
        return exame;
    }
}
