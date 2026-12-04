package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Relatorio;
import util.Conexao;

// Selects quantitativos do relatorio mensal. So le dados: nao insere, nao altera, nao apaga.
// Conta apenas as sessoes que tem data_sessao preenchida.
public class RelatorioDAO {

    // Parte do select que se repete nas duas consultas (os "calculos" do relatorio)
    private static final String CALCULOS =
          "coalesce(sum(case when s.status = 'REALIZADA' then s.lucro else 0 end), 0) as lucro, "
        + "coalesce(sum(case when s.status = 'REALIZADA' then 1 else 0 end), 0) as realizadas, "
        + "coalesce(sum(case when s.status = 'DESMARCADA' then 1 else 0 end), 0) as desmarcadas, "
        + "count(distinct case when s.status = 'REALIZADA' then s.idPaciente end) as atendidos, "
        + "count(distinct case when s.status = 'DESMARCADA' then s.idPaciente end) as desmarcaram, "
        + "coalesce(sum(case when s.status = 'REALIZADA' and s.progresso = 'VERDE' then 1 else 0 end), 0) as verde, "
        + "coalesce(sum(case when s.status = 'REALIZADA' and s.progresso = 'AMARELO' then 1 else 0 end), 0) as amarelo, "
        + "coalesce(sum(case when s.status = 'REALIZADA' and s.progresso = 'VERMELHO' then 1 else 0 end), 0) as vermelho ";

    // Numeros de um mes. Usa filtro.getIdUsuario() e filtro.getMes() (ex.: "2026-11").
    // Se nao houver sessoes no mes, volta tudo zerado.
    public Relatorio consultarMes(Relatorio filtro) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexao();
        String SQL = "select " + CALCULOS
                   + "from Sessao s join Paciente p on p.idPaciente = s.idPaciente "
                   + "where p.idUsuario = ? and date_format(s.data_sessao, '%Y-%m') = ?";
        PreparedStatement comando = con.prepareStatement(SQL);
        comando.setInt(1, filtro.getIdUsuario());
        comando.setString(2, filtro.getMes());
        ResultSet rs = comando.executeQuery();
        Relatorio achado = new Relatorio();
        achado.setIdUsuario(filtro.getIdUsuario());
        achado.setMes(filtro.getMes());
        if (rs.next()) {                                 // com funcao de soma/contagem sempre volta 1 linha
            achado.setLucro(rs.getDouble("lucro"));
            achado.setSessoesRealizadas(rs.getInt("realizadas"));
            achado.setSessoesDesmarcadas(rs.getInt("desmarcadas"));
            achado.setPacientesAtendidos(rs.getInt("atendidos"));
            achado.setPacientesDesmarcaram(rs.getInt("desmarcaram"));
            achado.setProgressoVerde(rs.getInt("verde"));
            achado.setProgressoAmarelo(rs.getInt("amarelo"));
            achado.setProgressoVermelho(rs.getInt("vermelho"));
        }
        con.close();
        return achado;
    }

    // Comparacao entre meses: os ultimos "quantidade" meses que tem sessoes, do mais recente para o mais antigo
    public List<Relatorio> consultarUltimosMeses(Relatorio filtro, int quantidade) throws ClassNotFoundException, SQLException {
        Connection con = Conexao.getConexao();
        String SQL = "select date_format(s.data_sessao, '%Y-%m') as mes, " + CALCULOS
                   + "from Sessao s join Paciente p on p.idPaciente = s.idPaciente "
                   + "where p.idUsuario = ? and s.data_sessao is not null "
                   + "group by date_format(s.data_sessao, '%Y-%m') "
                   + "order by mes desc limit ?";
        PreparedStatement comando = con.prepareStatement(SQL);
        comando.setInt(1, filtro.getIdUsuario());
        comando.setInt(2, quantidade);
        ResultSet rs = comando.executeQuery();
        List<Relatorio> lista = new ArrayList<Relatorio>();
        while (rs.next()) {
            Relatorio achado = new Relatorio();
            achado.setIdUsuario(filtro.getIdUsuario());
            achado.setMes(rs.getString("mes"));
            achado.setLucro(rs.getDouble("lucro"));
            achado.setSessoesRealizadas(rs.getInt("realizadas"));
            achado.setSessoesDesmarcadas(rs.getInt("desmarcadas"));
            achado.setPacientesAtendidos(rs.getInt("atendidos"));
            achado.setPacientesDesmarcaram(rs.getInt("desmarcaram"));
            achado.setProgressoVerde(rs.getInt("verde"));
            achado.setProgressoAmarelo(rs.getInt("amarelo"));
            achado.setProgressoVermelho(rs.getInt("vermelho"));
            lista.add(achado);
        }
        con.close();
        return lista;
    }
}
