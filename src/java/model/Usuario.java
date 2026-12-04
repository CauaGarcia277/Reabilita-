/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author garci
 */
public class Usuario {
    private int id;
    private String userLogin;
    private String senha;
    
    public void setId( int id){
        this.id = id;
    }
    
    public int getId(){
        return id;
    }
    
    public void setUserLogin(String userLogin){
        this.userLogin = userLogin;
    }
    
    public String getUserLogin(){
        return userLogin;
    }
    
    public void setSenha(String senha){
        this.senha = senha;
    }
    
    public String getSenha(){
        return senha;
    }
    
}
