package controller;

import DAO.PacienteDAO;
import DAO.SessaoDAO;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Paciente;
import model.Sessao;
import model.Usuario;
import util.Formato;
import util.Validacao;

/**
 * CRUD das sessoes de um paciente, mais "GERAR" (cria varias sessoes agendadas de uma vez).
 */
@WebServlet(name = "controle_sessao", urlPatterns = {"/controle_sessao"})
public class controle_sessao extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        HttpSession sessao = request.getSession(false);
        Usuario logado = sessao == null ? null : (Usuario) sessao.getAttribute("usuario");
        if (logado == null) {
            response.sendRedirect("index.html");
            return;
        }

        String op = request.getParameter("op");
        if (op == null) {
            op = "";
        }
        boolean mudaDados = op.equals("CADASTRAR") || op.equals("EFETIVAR ATUALIZACAO")
                || op.equals("DELETAR") || op.equals("GERAR");
        if (mudaDados && !"POST".equals(request.getMethod())) {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }

        SessaoDAO sdao = new SessaoDAO();
        PacienteDAO pdao = new PacienteDAO();

        try {
            if (op.equals("NOVA")) {
                // formulario de sessao nova, ja com o proximo numero, a data de hoje e "realizada"
                Paciente paciente = buscarPaciente(pdao, logado, Validacao.inteiro(request.getParameter("txtidpaciente")));
                if (paciente.getIdPaciente() == 0) {
                    naoEncontrado(request, response);
                    return;
                }
                Sessao filtro = new Sessao();
                filtro.setIdPaciente(paciente.getIdPaciente());
                Map<String, String> v = new HashMap<String, String>();
                v.put("txtnumero", String.valueOf(sdao.proximoNumero(filtro)));
                v.put("txtdata", LocalDate.now().toString());
                v.put("txtstatus", Sessao.REALIZADA);
                mostrarFormulario(request, response, paciente, false, v, new ArrayList<String>());

            } else if (op.equals("CADASTRAR") || op.equals("EFETIVAR ATUALIZACAO")) {
                boolean edicao = op.equals("EFETIVAR ATUALIZACAO");
                salvar(request, response, logado, edicao);

            } else if (op.equals("ATUALIZAR")) {
                // abre o formulario de edicao ja preenchido
                Sessao filtro = new Sessao();
                filtro.setIdSessao(Validacao.inteiro(request.getParameter("txtid")));
                Sessao atual = sdao.consultarById(filtro);
                Paciente paciente = buscarPaciente(pdao, logado, atual.getIdPaciente());
                if (atual.getIdSessao() == 0 || paciente.getIdPaciente() == 0) {
                    naoEncontrado(request, response);
                    return;
                }
                Map<String, String> v = new HashMap<String, String>();
                v.put("txtid", String.valueOf(atual.getIdSessao()));
                v.put("txtnumero", String.valueOf(atual.getNumeroSessao()));
                v.put("txtdata", atual.getDataSessao());
                v.put("txtstatus", atual.getStatus());
                v.put("txtprogresso", atual.getProgresso());
                v.put("txtlucro", Formato.numeroBR(atual.getLucro()));
                v.put("txtobservacao", atual.getObservacao());
                v.put("txttratamento", atual.getTratamentoAdicional());
                v.put("txtresposta", atual.getRespostaPosAtendimento());
                v.put("txtplanejamento", atual.getPlanejamentoProxSessao());
                mostrarFormulario(request, response, paciente, true, v, new ArrayList<String>());

            } else if (op.equals("DELETAR")) {
                Sessao s = new Sessao();
                s.setIdSessao(Validacao.inteiro(request.getParameter("txtid")));
                s = sdao.consultarById(s);
                Paciente paciente = buscarPaciente(pdao, logado, s.getIdPaciente());
                if (s.getIdSessao() == 0 || paciente.getIdPaciente() == 0) {
                    naoEncontrado(request, response);
                    return;
                }
                sdao.deletar(s);
                response.sendRedirect("controle_paciente?op=CONSULTAR+BY+ID&txtid=" + s.getIdPaciente() + "&msg=sessao_excluida");

            } else if (op.equals("GERAR")) {
                // cria de 1 a 30 sessoes agendadas, sem data, nos proximos numeros
                Paciente paciente = buscarPaciente(pdao, logado, Validacao.inteiro(request.getParameter("txtidpaciente")));
                if (paciente.getIdPaciente() == 0) {
                    naoEncontrado(request, response);
                    return;
                }
                int quantidade = Math.max(1, Math.min(30, Validacao.inteiro(request.getParameter("txtquantidade"))));
                Sessao filtro = new Sessao();
                filtro.setIdPaciente(paciente.getIdPaciente());
                int numero = sdao.proximoNumero(filtro);
                for (int i = 0; i < quantidade; i++) {
                    Sessao nova = new Sessao();
                    nova.setIdPaciente(paciente.getIdPaciente());
                    nova.setNumeroSessao(numero + i);
                    nova.setStatus(Sessao.AGENDADA);
                    nova.setLucro(0);
                    sdao.cadastrar(nova);
                }
                response.sendRedirect("controle_paciente?op=CONSULTAR+BY+ID&txtid=" + paciente.getIdPaciente() + "&msg=sessoes_geradas");

            } else {
                response.sendRedirect("controle_paciente?op=CONSULTAR+TODOS");
            }
        } catch (ClassNotFoundException | SQLException ex) {
            System.out.println("Erro ClassNotFound: " + ex.getMessage());
            request.setAttribute("message", "Sessão");
            request.getRequestDispatcher("erro.jsp").forward(request, response);
        }
    }

    // Valida o formulario e grava a sessao (cadastro novo ou edicao)
    private void salvar(HttpServletRequest request, HttpServletResponse response, Usuario logado, boolean edicao)
            throws ServletException, IOException, ClassNotFoundException, SQLException {
        SessaoDAO sdao = new SessaoDAO();
        PacienteDAO pdao = new PacienteDAO();

        // valores digitados: se houver erro, voltam para o formulario
        String[] campos = {"txtid", "txtidpaciente", "txtnumero", "txtdata", "txtstatus", "txtprogresso", "txtlucro",
            "txtobservacao", "txttratamento", "txtresposta", "txtplanejamento"};
        Map<String, String> v = new HashMap<String, String>();
        for (String campo : campos) {
            String valor = request.getParameter(campo);
            v.put(campo, valor == null ? "" : valor);
        }

        // a sessao so pode ser de um paciente do usuario logado
        int idPaciente = Validacao.inteiro(v.get("txtidpaciente"));
        Sessao atual = new Sessao();
        if (edicao) {
            atual.setIdSessao(Validacao.inteiro(v.get("txtid")));
            atual = sdao.consultarById(atual);
            idPaciente = atual.getIdPaciente();          // o paciente da sessao vem do banco, nao do formulario
            if (atual.getIdSessao() == 0) {
                naoEncontrado(request, response);
                return;
            }
        }
        Paciente paciente = buscarPaciente(pdao, logado, idPaciente);
        if (paciente.getIdPaciente() == 0) {
            naoEncontrado(request, response);
            return;
        }

        List<String> erros = new ArrayList<String>();
        int numero = Validacao.inteiro(v.get("txtnumero"));
        if (numero < 1 || numero > 999) {
            erros.add("O número da sessão deve ser entre 1 e 999.");
        }
        String status = Validacao.limpar(v.get("txtstatus"));
        if (!status.equals(Sessao.AGENDADA) && !status.equals(Sessao.REALIZADA) && !status.equals(Sessao.DESMARCADA)) {
            erros.add("Escolha a situação da sessão.");
        }
        String textoData = Validacao.limpar(v.get("txtdata"));
        LocalDate data = Validacao.data(textoData);
        if (!textoData.isEmpty() && data == null) {
            erros.add("Data inválida.");
        }
        boolean precisaData = status.equals(Sessao.REALIZADA) || status.equals(Sessao.DESMARCADA);
        if (precisaData && textoData.isEmpty()) {
            erros.add("Informe a data da sessão.");
        }
        // progresso e lucro so valem para sessao realizada
        String progresso = Validacao.limpar(v.get("txtprogresso"));
        BigDecimal lucro = BigDecimal.ZERO;
        if (status.equals(Sessao.REALIZADA)) {
            if (!progresso.equals(Sessao.VERDE) && !progresso.equals(Sessao.AMARELO) && !progresso.equals(Sessao.VERMELHO)) {
                erros.add("Escolha o progresso do paciente nesta sessão.");
            }
            lucro = Validacao.dinheiro(v.get("txtlucro"));
            if (lucro == null) {
                erros.add("Informe o lucro da sessão, de 0,00 a 9.999,99 (ex: 150,00).");
            }
        } else {
            progresso = "";
        }
        String[][] textos = {
            {"txtobservacao", "Observação"}, {"txttratamento", "Tratamento adicional"},
            {"txtresposta", "Resposta após o atendimento"}, {"txtplanejamento", "Planejamento da próxima sessão"}};
        for (String[] campo : textos) {
            if (Validacao.limpar(v.get(campo[0])).length() > 100) {
                erros.add(campo[1] + ": no máximo 100 caracteres.");
            }
        }
        if (!erros.isEmpty()) {
            mostrarFormulario(request, response, paciente, edicao, v, erros);
            return;
        }

        Sessao s = new Sessao();
        s.setIdPaciente(paciente.getIdPaciente());
        s.setNumeroSessao(numero);
        s.setDataSessao(data == null ? null : data.toString());
        s.setStatus(status);
        s.setProgresso(Validacao.nuloSeVazio(progresso));
        s.setLucro(lucro.doubleValue());
        s.setObservacao(Validacao.nuloSeVazio(v.get("txtobservacao")));
        s.setTratamentoAdicional(Validacao.nuloSeVazio(v.get("txttratamento")));
        s.setRespostaPosAtendimento(Validacao.nuloSeVazio(v.get("txtresposta")));
        s.setPlanejamentoProxSessao(Validacao.nuloSeVazio(v.get("txtplanejamento")));
        if (edicao) {
            s.setIdSessao(atual.getIdSessao());
            sdao.atualizar(s);
        } else {
            sdao.cadastrar(s);
        }
        response.sendRedirect("controle_paciente?op=CONSULTAR+BY+ID&txtid=" + paciente.getIdPaciente() + "&msg=sessao_salva");
    }

    // Paciente do usuario logado (volta vazio, idPaciente = 0, se nao existir ou for de outro usuario)
    private Paciente buscarPaciente(PacienteDAO pdao, Usuario logado, int idPaciente)
            throws ClassNotFoundException, SQLException {
        Paciente filtro = new Paciente();
        filtro.setIdPaciente(idPaciente);
        filtro.setIdUsuario(logado.getId());
        return pdao.consultarById(filtro);
    }

    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response, Paciente paciente,
            boolean edicao, Map<String, String> v, List<String> erros) throws ServletException, IOException {
        request.setAttribute("p", paciente);
        request.setAttribute("edicao", edicao);
        request.setAttribute("v", v);
        request.setAttribute("erros", erros);
        request.getRequestDispatcher("sessaoform.jsp").forward(request, response);
    }

    private void naoEncontrado(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("titulo", "Sessão não encontrada");
        request.setAttribute("detalhe", "Essa sessão não existe ou não é de um paciente seu.");
        request.getRequestDispatcher("erro.jsp").forward(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    public String getServletInfo() {
        return "CRUD de sessao";
    }
}
