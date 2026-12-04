package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import model.Sessao;
import util.Conexao;

public class SessaoDAO {

    public void cadastrar(Sessao s) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexao();
        String SQL = "insert into Sessao(idPaciente, numero_sessao, data_sessao, status, observacao, progresso, "
                   + "tratamento_adicional, resposta_pos_atendimento, planejamento_prox_sessao, lucro) "
                   + "values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        PreparedStatement comando = con.prepareStatement(SQL);
        comando.setInt(1, s.getIdPaciente());
        comando.setInt(2, s.getNumeroSessao());
        if (s.getDataSessao() == null || s.getDataSessao().isEmpty()) {
            comando.setNull(3, Types.DATE);              // data e opcional (sessao ainda sem data)
        } else {
            comando.setString(3, s.getDataSessao());     // formato yyyy-MM-dd
        }
        comando.setString(4, s.getStatus());             // AGENDADA, REALIZADA ou DESMARCADA
        comando.setString(5, s.getObservacao());
        comando.setString(6, s.getProgresso());          // VERDE, AMARELO ou VERMELHO
        comando.setString(7, s.getTratamentoAdicional());
        comando.setString(8, s.getRespostaPosAtendimento());
        comando.setString(9, s.getPlanejamentoProxSessao());
        comando.setDouble(10, s.getLucro());
        comando.execute();
        con.close();
    }

    public void atualizar(Sessao s) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexao();
        String SQL = "update Sessao set numero_sessao = ?, data_sessao = ?, status = ?, observacao = ?, progresso = ?, "
                   + "tratamento_adicional = ?, resposta_pos_atendimento = ?, planejamento_prox_sessao = ?, "
                   + "lucro = ? where idSessao = ?";
        PreparedStatement comando = con.prepareStatement(SQL);
        comando.setInt(1, s.getNumeroSessao());
        if (s.getDataSessao() == null || s.getDataSessao().isEmpty()) {
            comando.setNull(2, Types.DATE);
        } else {
            comando.setString(2, s.getDataSessao());
        }
        comando.setString(3, s.getStatus());
        comando.setString(4, s.getObservacao());
        comando.setString(5, s.getProgresso());
        comando.setString(6, s.getTratamentoAdicional());
        comando.setString(7, s.getRespostaPosAtendimento());
        comando.setString(8, s.getPlanejamentoProxSessao());
        comando.setDouble(9, s.getLucro());
        comando.setInt(10, s.getIdSessao());
        comando.execute();
        con.close();
    }

    public void deletar(Sessao s) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexao();
        String SQL = "delete from Sessao where idSessao = ?";
        PreparedStatement comando = con.prepareStatement(SQL);
        comando.setInt(1, s.getIdSessao());
        comando.execute();
        con.close();
    }

    public Sessao consultarById(Sessao s) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexao();
        String SQL = "select * from Sessao where idSessao = ?";
        PreparedStatement comando = con.prepareStatement(SQL);
        comando.setInt(1, s.getIdSessao());
        ResultSet rs = comando.executeQuery();
        Sessao achada = new Sessao();                    // se nao achar, volta vazia (idSessao = 0)
        if (rs.next()) {
            achada.setIdSessao(rs.getInt("idSessao"));
            achada.setIdPaciente(rs.getInt("idPaciente"));
            achada.setNumeroSessao(rs.getInt("numero_sessao"));
            achada.setDataSessao(rs.getString("data_sessao"));
            achada.setStatus(rs.getString("status"));
            achada.setObservacao(rs.getString("observacao"));
            achada.setProgresso(rs.getString("progresso"));
            achada.setTratamentoAdicional(rs.getString("tratamento_adicional"));
            achada.setRespostaPosAtendimento(rs.getString("resposta_pos_atendimento"));
            achada.setPlanejamentoProxSessao(rs.getString("planejamento_prox_sessao"));
            achada.setLucro(rs.getDouble("lucro"));
        }
        con.close();
        return achada;
    }

    // Todas as sessoes de um paciente, na ordem em que acontecem
    public List<Sessao> consultarByPaciente(Sessao filtro) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexao();
        String SQL = "select * from Sessao where idPaciente = ? order by numero_sessao";
        PreparedStatement comando = con.prepareStatement(SQL);
        comando.setInt(1, filtro.getIdPaciente());
        ResultSet rs = comando.executeQuery();
        List<Sessao> lista = new ArrayList<Sessao>();
        while (rs.next()) {
            Sessao achada = new Sessao();
            achada.setIdSessao(rs.getInt("idSessao"));
            achada.setIdPaciente(rs.getInt("idPaciente"));
            achada.setNumeroSessao(rs.getInt("numero_sessao"));
            achada.setDataSessao(rs.getString("data_sessao"));
            achada.setStatus(rs.getString("status"));
            achada.setObservacao(rs.getString("observacao"));
            achada.setProgresso(rs.getString("progresso"));
            achada.setTratamentoAdicional(rs.getString("tratamento_adicional"));
            achada.setRespostaPosAtendimento(rs.getString("resposta_pos_atendimento"));
            achada.setPlanejamentoProxSessao(rs.getString("planejamento_prox_sessao"));
            achada.setLucro(rs.getDouble("lucro"));
            lista.add(achada);
        }
        con.close();
        return lista;
    }

    // Proximo numero de sessao do paciente (1 se ainda nao tem nenhuma)
    public int proximoNumero(Sessao filtro) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexao();
        String SQL = "select coalesce(max(numero_sessao), 0) + 1 from Sessao where idPaciente = ?";
        PreparedStatement comando = con.prepareStatement(SQL);
        comando.setInt(1, filtro.getIdPaciente());
        ResultSet rs = comando.executeQuery();
        rs.next();
        int proximo = rs.getInt(1);
        con.close();
        return proximo;
    }
}
