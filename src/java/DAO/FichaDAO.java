package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.Ficha;
import util.Conexao;

public class FichaDAO {

    public void cadastrar(Ficha f) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexao();
        String SQL = "insert into Ficha(idPaciente, intolerancia, metodo_tratamento, queixa_principal, plano_terapeutico) "
                   + "values (?, ?, ?, ?, ?)";
        PreparedStatement comando = con.prepareStatement(SQL);
        comando.setInt(1, f.getIdPaciente());
        comando.setString(2, f.getIntolerancia());
        comando.setString(3, f.getMetodoTratamento());
        comando.setString(4, f.getQueixaPrincipal());
        comando.setString(5, f.getPlanoTerapeutico());
        comando.execute();
        con.close();
    }

    public void atualizar(Ficha f) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexao();
        String SQL = "update Ficha set intolerancia = ?, metodo_tratamento = ?, queixa_principal = ?, "
                   + "plano_terapeutico = ? where idFicha = ?";
        PreparedStatement comando = con.prepareStatement(SQL);
        comando.setString(1, f.getIntolerancia());
        comando.setString(2, f.getMetodoTratamento());
        comando.setString(3, f.getQueixaPrincipal());
        comando.setString(4, f.getPlanoTerapeutico());
        comando.setInt(5, f.getIdFicha());
        comando.execute();
        con.close();
    }

    // Apaga so a ficha (e, pelo CASCADE, seus exames e CIDs). O paciente continua cadastrado
    public void deletar(Ficha f) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexao();
        String SQL = "delete from Ficha where idFicha = ?";
        PreparedStatement comando = con.prepareStatement(SQL);
        comando.setInt(1, f.getIdFicha());
        comando.execute();
        con.close();
    }

    public Ficha consultarById(Ficha f) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexao();
        String SQL = "select * from Ficha where idFicha = ?";
        PreparedStatement comando = con.prepareStatement(SQL);
        comando.setInt(1, f.getIdFicha());
        ResultSet rs = comando.executeQuery();
        Ficha achada = new Ficha();                      // se nao achar, volta vazia (idFicha = 0)
        if (rs.next()) {
            achada.setIdFicha(rs.getInt("idFicha"));
            achada.setIdPaciente(rs.getInt("idPaciente"));
            achada.setIntolerancia(rs.getString("intolerancia"));
            achada.setMetodoTratamento(rs.getString("metodo_tratamento"));
            achada.setQueixaPrincipal(rs.getString("queixa_principal"));
            achada.setPlanoTerapeutico(rs.getString("plano_terapeutico"));
        }
        con.close();
        return achada;
    }

    // Ficha de um paciente. Tambem serve, logo apos cadastrar a ficha, para descobrir o idFicha
    // gerado e assim poder gravar os exames e os CIDs
    public Ficha consultarByPaciente(Ficha f) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexao();
        String SQL = "select * from Ficha where idPaciente = ? order by idFicha desc limit 1";
        PreparedStatement comando = con.prepareStatement(SQL);
        comando.setInt(1, f.getIdPaciente());
        ResultSet rs = comando.executeQuery();
        Ficha achada = new Ficha();
        if (rs.next()) {
            achada.setIdFicha(rs.getInt("idFicha"));
            achada.setIdPaciente(rs.getInt("idPaciente"));
            achada.setIntolerancia(rs.getString("intolerancia"));
            achada.setMetodoTratamento(rs.getString("metodo_tratamento"));
            achada.setQueixaPrincipal(rs.getString("queixa_principal"));
            achada.setPlanoTerapeutico(rs.getString("plano_terapeutico"));
        }
        con.close();
        return achada;
    }
}
