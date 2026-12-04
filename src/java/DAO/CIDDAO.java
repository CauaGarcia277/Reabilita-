package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.CID;
import util.Conexao;

// A tabela CID e um catalogo de codigos. A tabela Ficha_CID liga cada ficha aos seus CIDs.
public class CIDDAO {

    // Cadastra um codigo novo no catalogo (ex.: M545)
    public void cadastrar(CID c) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexao();
        String SQL = "insert into CID(CID) values (?)";
        PreparedStatement comando = con.prepareStatement(SQL);
        comando.setString(1, c.getCID());
        comando.execute();
        con.close();
    }

    // Procura o codigo no catalogo. Se nao achar volta vazio (idCID = 0) e o controller cadastra
    public CID consultarByCodigo(CID c) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexao();
        String SQL = "select * from CID where CID = ?";
        PreparedStatement comando = con.prepareStatement(SQL);
        comando.setString(1, c.getCID());
        ResultSet rs = comando.executeQuery();
        CID achado = new CID();
        if (rs.next()) {
            achado.setIdCID(rs.getInt("idCid"));
            achado.setCID(rs.getString("CID"));
        }
        con.close();
        return achado;
    }

    // Liga um CID do catalogo a uma ficha (usa c.getIdFicha() e c.getIdCID())
    public void vincular(CID c) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexao();
        String SQL = "insert into Ficha_CID(idFicha, idCID) values (?, ?)";
        PreparedStatement comando = con.prepareStatement(SQL);
        comando.setInt(1, c.getIdFicha());
        comando.setInt(2, c.getIdCID());
        comando.execute();
        con.close();
    }

    // Remove todas as ligacoes da ficha (usado ao atualizar: remove e liga de novo)
    public void desvincularByFicha(CID c) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexao();
        String SQL = "delete from Ficha_CID where idFicha = ?";
        PreparedStatement comando = con.prepareStatement(SQL);
        comando.setInt(1, c.getIdFicha());
        comando.execute();
        con.close();
    }

    // CIDs de uma ficha
    public List<CID> consultarByFicha(CID filtro) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexao();
        String SQL = "select c.idCid, c.CID from CID c "
                   + "join Ficha_CID fc on fc.idCID = c.idCid "
                   + "where fc.idFicha = ? order by c.CID";
        PreparedStatement comando = con.prepareStatement(SQL);
        comando.setInt(1, filtro.getIdFicha());
        ResultSet rs = comando.executeQuery();
        List<CID> lista = new ArrayList<CID>();
        while (rs.next()) {
            CID achado = new CID();
            achado.setIdCID(rs.getInt("idCid"));
            achado.setIdFicha(filtro.getIdFicha());
            achado.setCID(rs.getString("CID"));
            lista.add(achado);
        }
        con.close();
        return lista;
    }

    public List<CID> consultarTodos() throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexao();
        String SQL = "select * from CID order by CID";
        PreparedStatement comando = con.prepareStatement(SQL);
        ResultSet rs = comando.executeQuery();
        List<CID> lista = new ArrayList<CID>();
        while (rs.next()) {
            CID achado = new CID();
            achado.setIdCID(rs.getInt("idCid"));
            achado.setCID(rs.getString("CID"));
            lista.add(achado);
        }
        con.close();
        return lista;
    }
}
