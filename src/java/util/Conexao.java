/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

/**
 *
 * @author garci
 */
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexao {
    public static Connection getConexao() throws ClassNotFoundException, SQLException{
    
        String DRIVER = "com.mysql.cj.jdbc.Driver";
        String URL = "jdbc:mysql://localhost:3306/Reabelita";
        String USERNAME = "USERNAME";
        String PASSWORD = "PASSWORD";
        
        Class.forName(DRIVER);
        
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
        
    
    }
}
