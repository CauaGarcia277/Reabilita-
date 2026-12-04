package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.Usuario;
import util.Conexao;

public class UsuarioDAO {

    public void cadastrar(Usuario u) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexao();                                   // 1. conecta
        String SQL = "insert into Usuario(userLogin, senha) values (?, ?)";      // 2. SQL
        PreparedStatement comando = con.prepareStatement(SQL);                   // 3. prepara
        comando.setString(1, u.getUserLogin());                                  // 4. define
        comando.setString(2, u.getSenha());
        comando.execute();                                                       // 5. executa
        con.close();                                                             // 6. fecha
    }

    public void atualizar(Usuario u) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexao();
        String SQL = "update Usuario set userLogin = ?, senha = ? where idUsuario = ?";
        PreparedStatement comando = con.prepareStatement(SQL);
        comando.setString(1, u.getUserLogin());
        comando.setString(2, u.getSenha());
        comando.setInt(3, u.getId());
        comando.execute();
        con.close();
    }

    // Apaga o usuario e, por causa do ON DELETE CASCADE, tambem seus pacientes, fichas e sessoes
    public void deletar(Usuario u) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexao();
        String SQL = "delete from Usuario where idUsuario = ?";
        PreparedStatement comando = con.prepareStatement(SQL);
        comando.setInt(1, u.getId());
        comando.execute();
        con.close();
    }

    public Usuario consultarById(Usuario u) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexao();
        String SQL = "select * from Usuario where idUsuario = ?";
        PreparedStatement comando = con.prepareStatement(SQL);
        comando.setInt(1, u.getId());
        ResultSet rs = comando.executeQuery();
        Usuario achado = new Usuario();                  // se nao achar, volta vazio (id = 0)
        if (rs.next()) {
            achado.setId(rs.getInt("idUsuario"));
            achado.setUserLogin(rs.getString("userLogin"));
            achado.setSenha(rs.getString("senha"));
        }
        con.close();
        return achado;
    }

    // Usado no login: busca pelo userLogin; o controller compara a senha
    public Usuario consultarByLogin(Usuario u) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexao();
        String SQL = "select * from Usuario where userLogin = ?";
        PreparedStatement comando = con.prepareStatement(SQL);
        comando.setString(1, u.getUserLogin());
        ResultSet rs = comando.executeQuery();
        Usuario achado = new Usuario();
        if (rs.next()) {
            achado.setId(rs.getInt("idUsuario"));
            achado.setUserLogin(rs.getString("userLogin"));
            achado.setSenha(rs.getString("senha"));
        }
        con.close();
        return achado;
    }

    // true se ja existe OUTRO usuario com esse login (no cadastro novo o id vale 0)
    public boolean existeLogin(Usuario u) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexao();
        String SQL = "select count(*) from Usuario where userLogin = ? and idUsuario <> ?";
        PreparedStatement comando = con.prepareStatement(SQL);
        comando.setString(1, u.getUserLogin());
        comando.setInt(2, u.getId());
        ResultSet rs = comando.executeQuery();
        rs.next();
        boolean existe = rs.getInt(1) > 0;
        con.close();
        return existe;
    }
}
