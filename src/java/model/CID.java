/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author garci
 */
public class CID {
    private int idCID;
    private int idFicha;
    private String CID;
    
    public void setIdCID(int idCID){
        this.idCID = idCID;
    }
    
    public int getIdCID(){
        return idCID;
    }
    
    public void setIdFicha(int idFicha){
        this.idFicha = idFicha;
    }
    
    public int getIdFicha(){
        return idFicha;
    }
    
    public void setCID(String CID){
        this.CID = CID;
    }
    
    public String getCID(){
        return CID;
    }
}
