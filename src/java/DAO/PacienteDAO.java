package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Paciente;
import util.Conexao;

public class PacienteDAO {

    public void cadastrar(Paciente p) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexao();
        String SQL = "insert into Paciente(idUsuario, nome, CPF, data_nascimento, contato, cep) "
                   + "values (?, ?, ?, ?, ?, ?)";
        PreparedStatement comando = con.prepareStatement(SQL);
        comando.setInt(1, p.getIdUsuario());
        comando.setString(2, p.getNome());
        comando.setString(3, p.getCpf());
        comando.setString(4, p.getDataNascimento());     // formato yyyy-MM-dd
        comando.setString(5, p.getContato());
        comando.setString(6, p.getCep());
        comando.execute();
        con.close();
    }

    public void atualizar(Paciente p) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexao();
        String SQL = "update Paciente set nome = ?, CPF = ?, data_nascimento = ?, contato = ?, cep = ? "
                   + "where idPaciente = ? and idUsuario = ?";
        PreparedStatement comando = con.prepareStatement(SQL);
        comando.setString(1, p.getNome());
        comando.setString(2, p.getCpf());
        comando.setString(3, p.getDataNascimento());
        comando.setString(4, p.getContato());
        comando.setString(5, p.getCep());
        comando.setInt(6, p.getIdPaciente());
        comando.setInt(7, p.getIdUsuario());
        comando.execute();
        con.close();
    }

    // O ON DELETE CASCADE apaga junto a ficha, os exames, os CIDs da ficha e as sessoes
    public void deletar(Paciente p) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexao();
        String SQL = "delete from Paciente where idPaciente = ? and idUsuario = ?";
        PreparedStatement comando = con.prepareStatement(SQL);
        comando.setInt(1, p.getIdPaciente());
        comando.setInt(2, p.getIdUsuario());
        comando.execute();
        con.close();
    }

    // Todos os consultar filtram por idUsuario: cada fisioterapeuta ve so os proprios pacientes
    public Paciente consultarById(Paciente p) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexao();
        String SQL = "select * from Paciente where idPaciente = ? and idUsuario = ?";
        PreparedStatement comando = con.prepareStatement(SQL);
        comando.setInt(1, p.getIdPaciente());
        comando.setInt(2, p.getIdUsuario());
        ResultSet rs = comando.executeQuery();
        Paciente achado = new Paciente();                // se nao achar, volta vazio (idPaciente = 0)
        if (rs.next()) {
            achado.setIdPaciente(rs.getInt("idPaciente"));
            achado.setIdUsuario(rs.getInt("idUsuario"));
            achado.setNome(rs.getString("nome"));
            achado.setCpf(rs.getString("CPF"));
            achado.setDataNascimento(rs.getString("data_nascimento"));
            achado.setContato(rs.getString("contato"));
            achado.setCep(rs.getString("cep"));
        }
        con.close();
        return achado;
    }

    // Depois de cadastrar o paciente, o controller usa este metodo para descobrir o idPaciente
    // gerado e assim poder criar a ficha dele
    public Paciente consultarByCpf(Paciente p) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexao();
        String SQL = "select * from Paciente where CPF = ? and idUsuario = ?";
        PreparedStatement comando = con.prepareStatement(SQL);
        comando.setString(1, p.getCpf());
        comando.setInt(2, p.getIdUsuario());
        ResultSet rs = comando.executeQuery();
        Paciente achado = new Paciente();
        if (rs.next()) {
            achado.setIdPaciente(rs.getInt("idPaciente"));
            achado.setIdUsuario(rs.getInt("idUsuario"));
            achado.setNome(rs.getString("nome"));
            achado.setCpf(rs.getString("CPF"));
            achado.setDataNascimento(rs.getString("data_nascimento"));
            achado.setContato(rs.getString("contato"));
            achado.setCep(rs.getString("cep"));
        }
        con.close();
        return achado;
    }

    // Busca por parte do nome ("Buscar por pacientes")
    public List<Paciente> consultarByNome(Paciente p) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexao();
        String SQL = "select * from Paciente where nome like ? and idUsuario = ? order by nome";
        PreparedStatement comando = con.prepareStatement(SQL);
        comando.setString(1, "%" + p.getNome() + "%");
        comando.setInt(2, p.getIdUsuario());
        ResultSet rs = comando.executeQuery();
        List<Paciente> lista = new ArrayList<Paciente>();
        while (rs.next()) {
            Paciente achado = new Paciente();
            achado.setIdPaciente(rs.getInt("idPaciente"));
            achado.setIdUsuario(rs.getInt("idUsuario"));
            achado.setNome(rs.getString("nome"));
            achado.setCpf(rs.getString("CPF"));
            achado.setDataNascimento(rs.getString("data_nascimento"));
            achado.setContato(rs.getString("contato"));
            achado.setCep(rs.getString("cep"));
            lista.add(achado);
        }
        con.close();
        return lista;
    }

    public List<Paciente> consultarTodos(Paciente p) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexao();
        String SQL = "select * from Paciente where idUsuario = ? order by nome";
        PreparedStatement comando = con.prepareStatement(SQL);
        comando.setInt(1, p.getIdUsuario());
        ResultSet rs = comando.executeQuery();
        List<Paciente> lista = new ArrayList<Paciente>();
        while (rs.next()) {
            Paciente achado = new Paciente();
            achado.setIdPaciente(rs.getInt("idPaciente"));
            achado.setIdUsuario(rs.getInt("idUsuario"));
            achado.setNome(rs.getString("nome"));
            achado.setCpf(rs.getString("CPF"));
            achado.setDataNascimento(rs.getString("data_nascimento"));
            achado.setContato(rs.getString("contato"));
            achado.setCep(rs.getString("cep"));
            lista.add(achado);
        }
        con.close();
        return lista;
    }

    // true se ja existe OUTRO paciente com esse CPF (no cadastro novo o idPaciente vale 0)
    public boolean existeCpf(Paciente p) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexao();
        String SQL = "select count(*) from Paciente where CPF = ? and idPaciente <> ?";
        PreparedStatement comando = con.prepareStatement(SQL);
        comando.setString(1, p.getCpf());
        comando.setInt(2, p.getIdPaciente());
        ResultSet rs = comando.executeQuery();
        rs.next();
        boolean existe = rs.getInt(1) > 0;
        con.close();
        return existe;
    }
}
