package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Exame_Complementar;
import util.Conexao;

public class ExameComplementarDAO {

    public void cadastrar(Exame_Complementar e) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexao();
        String SQL = "insert into Exame_complementar(idFicha, exame) values (?, ?)";
        PreparedStatement comando = con.prepareStatement(SQL);
        comando.setInt(1, e.getIdFicha());
        comando.setString(2, e.getExame());
        comando.execute();
        con.close();
    }

    public void atualizar(Exame_Complementar e) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexao();
        String SQL = "update Exame_complementar set exame = ? where idExame = ?";
        PreparedStatement comando = con.prepareStatement(SQL);
        comando.setString(1, e.getExame());
        comando.setInt(2, e.getIdExame());
        comando.execute();
        con.close();
    }

    public void deletar(Exame_Complementar e) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexao();
        String SQL = "delete from Exame_complementar where idExame = ?";
        PreparedStatement comando = con.prepareStatement(SQL);
        comando.setInt(1, e.getIdExame());
        comando.execute();
        con.close();
    }

    // Apaga todos os exames de uma ficha (usado ao atualizar a ficha: apaga e grava de novo)
    public void deletarByFicha(Exame_Complementar e) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexao();
        String SQL = "delete from Exame_complementar where idFicha = ?";
        PreparedStatement comando = con.prepareStatement(SQL);
        comando.setInt(1, e.getIdFicha());
        comando.execute();
        con.close();
    }

    public List<Exame_Complementar> consultarByFicha(Exame_Complementar filtro) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexao();
        String SQL = "select * from Exame_complementar where idFicha = ? order by idExame";
        PreparedStatement comando = con.prepareStatement(SQL);
        comando.setInt(1, filtro.getIdFicha());
        ResultSet rs = comando.executeQuery();
        List<Exame_Complementar> lista = new ArrayList<Exame_Complementar>();
        while (rs.next()) {
            Exame_Complementar achado = new Exame_Complementar();
            achado.setIdExame(rs.getInt("idExame"));
            achado.setIdFicha(rs.getInt("idFicha"));
            achado.setExame(rs.getString("exame"));
            lista.add(achado);
        }
        con.close();
        return lista;
    }
}
