package controller;

import DAO.CIDDAO;
import DAO.ExameComplementarDAO;
import DAO.FichaDAO;
import DAO.PacienteDAO;
import DAO.SessaoDAO;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.CID;
import model.Exame_Complementar;
import model.Ficha;
import model.Paciente;
import model.PacienteResumo;
import model.Sessao;
import model.Usuario;
import util.Formato;
import util.Validacao;

/**
 * CRUD do paciente. A ficha de avaliacao (com exames e CIDs) e gravada junto, no mesmo formulario.
 */
@WebServlet(name = "controle_paciente", urlPatterns = {"/controle_paciente"})
public class controle_paciente extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        // so entra quem esta logado
        HttpSession sessao = request.getSession(false);
        Usuario logado = sessao == null ? null : (Usuario) sessao.getAttribute("usuario");
        if (logado == null) {
            response.sendRedirect("index.html");
            return;
        }

        String op = request.getParameter("op");
        if (op == null) {
            op = "CONSULTAR TODOS";
        }
        // gravar e apagar so por formulario (POST), nunca por link
        boolean mudaDados = op.equals("CADASTRAR") || op.equals("EFETIVAR ATUALIZACAO")
                || op.equals("DELETAR") || op.equals("DELETAR FICHA");
        if (mudaDados && !"POST".equals(request.getMethod())) {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }

        PacienteDAO pdao = new PacienteDAO();
        Paciente p = new Paciente();
        p.setIdUsuario(logado.getId());                  // todo paciente pertence ao usuario logado

        if (op.equals("CONSULTAR TODOS")) {
            String busca = Validacao.limpar(request.getParameter("txtbusca"));
            try {
                List<Paciente> lpac;
                if (busca.isEmpty()) {
                    lpac = pdao.consultarTodos(p);
                } else if (busca.matches("[0-9.\\-\\s]+") && Validacao.soDigitos(busca).length() == 11) {
                    // 11 numeros: busca pelo CPF
                    p.setCpf(Validacao.soDigitos(busca));
                    Paciente achado = pdao.consultarByCpf(p);
                    lpac = new ArrayList<Paciente>();
                    if (achado.getIdPaciente() != 0) {
                        lpac.add(achado);
                    }
                } else {
                    p.setNome(busca);
                    lpac = pdao.consultarByNome(p);
                }
                // para cada paciente: quantas sessoes realizadas e a ultima evolucao
                SessaoDAO sdao = new SessaoDAO();
                List<PacienteResumo> lres = new ArrayList<PacienteResumo>();
                for (Paciente x : lpac) {
                    Sessao filtro = new Sessao();
                    filtro.setIdPaciente(x.getIdPaciente());
                    int realizadas = 0;
                    String ultimo = null;
                    for (Sessao s : sdao.consultarByPaciente(filtro)) {
                        if (Sessao.REALIZADA.equals(s.getStatus())) {
                            realizadas++;
                            if (s.getProgresso() != null) {
                                ultimo = s.getProgresso();
                            }
                        }
                    }
                    PacienteResumo r = new PacienteResumo();
                    r.setPaciente(x);
                    r.setSessoesRealizadas(realizadas);
                    r.setUltimoProgresso(ultimo);
                    lres.add(r);
                }
                request.setAttribute("lres", lres);
                request.setAttribute("busca", busca);
                request.setAttribute("aviso", Formato.textoAviso(request.getParameter("msg")));
                request.getRequestDispatcher("pacientes.jsp").forward(request, response);
            } catch (ClassNotFoundException | SQLException ex) {
                System.out.println("Erro ClassNotFound: " + ex.getMessage());
                request.setAttribute("message", "Consultar pacientes");
                request.getRequestDispatcher("erro.jsp").forward(request, response);
            }

        } else if (op.equals("NOVO")) {
            request.setAttribute("edicao", false);
            request.setAttribute("v", new HashMap<String, String>());
            request.getRequestDispatcher("pacienteform.jsp").forward(request, response);

        } else if (op.equals("CADASTRAR")) {
            salvar(request, response, logado, false);

        } else if (op.equals("EFETIVAR ATUALIZACAO")) {
            salvar(request, response, logado, true);

        } else if (op.equals("CONSULTAR BY ID")) {
            p.setIdPaciente(Validacao.inteiro(request.getParameter("txtid")));
            try {
                p = pdao.consultarById(p);
                if (p.getIdPaciente() == 0) {
                    naoEncontrado(request, response);
                    return;
                }
                Ficha ficha = carregarFicha(p.getIdPaciente());
                Sessao filtro = new Sessao();
                filtro.setIdPaciente(p.getIdPaciente());
                List<Sessao> lsessoes = new SessaoDAO().consultarByPaciente(filtro);
                request.setAttribute("p", p);
                request.setAttribute("ficha", ficha);
                request.setAttribute("lsessoes", lsessoes);
                request.setAttribute("aviso", Formato.textoAviso(request.getParameter("msg")));
                request.getRequestDispatcher("pacientever.jsp").forward(request, response);
            } catch (ClassNotFoundException | SQLException ex) {
                System.out.println("Erro ClassNotFound: " + ex.getMessage());
                request.setAttribute("message", "Consultar paciente");
                request.getRequestDispatcher("erro.jsp").forward(request, response);
            }

        } else if (op.equals("ATUALIZAR")) {
            // abre o formulario de edicao ja preenchido (a gravacao e o EFETIVAR ATUALIZACAO)
            p.setIdPaciente(Validacao.inteiro(request.getParameter("txtid")));
            try {
                p = pdao.consultarById(p);
                if (p.getIdPaciente() == 0) {
                    naoEncontrado(request, response);
                    return;
                }
                Ficha ficha = carregarFicha(p.getIdPaciente());
                Map<String, String> v = new HashMap<String, String>();
                v.put("txtid", String.valueOf(p.getIdPaciente()));
                v.put("txtnome", p.getNome());
                v.put("txtcpf", p.getCpf());
                v.put("txtnascimento", p.getDataNascimento());
                v.put("txtcontato", p.getContato());
                v.put("txtcep", p.getCep());
                v.put("txtintolerancia", ficha.getIntolerancia());
                v.put("txtmetodo", ficha.getMetodoTratamento());
                v.put("txtqueixa", ficha.getQueixaPrincipal());
                v.put("txtplano", ficha.getPlanoTerapeutico());
                StringBuilder cids = new StringBuilder();
                for (CID c : ficha.getListCID()) {
                    cids.append(cids.length() == 0 ? "" : ", ").append(c.getCID());
                }
                v.put("txtcids", cids.toString());
                StringBuilder exames = new StringBuilder();
                for (Exame_Complementar e : ficha.getListExame()) {
                    exames.append(exames.length() == 0 ? "" : "\n").append(e.getExame());
                }
                v.put("txtexames", exames.toString());
                request.setAttribute("edicao", true);
                request.setAttribute("v", v);
                request.getRequestDispatcher("pacienteform.jsp").forward(request, response);
            } catch (ClassNotFoundException | SQLException ex) {
                System.out.println("Erro ClassNotFound: " + ex.getMessage());
                request.setAttribute("message", "Atualizar");
                request.getRequestDispatcher("erro.jsp").forward(request, response);
            }

        } else if (op.equals("DELETAR")) {
            p.setIdPaciente(Validacao.inteiro(request.getParameter("txtid")));
            try {
                if (pdao.consultarById(p).getIdPaciente() == 0) {
                    naoEncontrado(request, response);
                    return;
                }
                pdao.deletar(p);                         // o CASCADE apaga ficha, exames, CIDs e sessoes
                response.sendRedirect("controle_paciente?op=CONSULTAR+TODOS&msg=paciente_excluido");
            } catch (ClassNotFoundException | SQLException ex) {
                System.out.println("Erro ClassNotFound: " + ex.getMessage());
                request.setAttribute("message", "Deletar");
                request.getRequestDispatcher("erro.jsp").forward(request, response);
            }

        } else if (op.equals("DELETAR FICHA")) {
            // apaga so a ficha: o paciente e as sessoes continuam cadastrados
            p.setIdPaciente(Validacao.inteiro(request.getParameter("txtid")));
            try {
                if (pdao.consultarById(p).getIdPaciente() == 0) {
                    naoEncontrado(request, response);
                    return;
                }
                Ficha filtro = new Ficha();
                filtro.setIdPaciente(p.getIdPaciente());
                Ficha ficha = new FichaDAO().consultarByPaciente(filtro);
                if (ficha.getIdFicha() != 0) {
                    new FichaDAO().deletar(ficha);
                }
                response.sendRedirect("controle_paciente?op=CONSULTAR+BY+ID&txtid=" + p.getIdPaciente() + "&msg=ficha_excluida");
            } catch (ClassNotFoundException | SQLException ex) {
                System.out.println("Erro ClassNotFound: " + ex.getMessage());
                request.setAttribute("message", "Deletar ficha");
                request.getRequestDispatcher("erro.jsp").forward(request, response);
            }

        } else {
            response.sendRedirect("controle_paciente?op=CONSULTAR+TODOS");
        }
    }

    /**
     * Valida o formulario e grava paciente + ficha (cadastro novo ou edicao).
     * Sem transacao: cada passo e um comando separado, na ordem
     * paciente -> ficha -> exames -> CIDs.
     */
    private void salvar(HttpServletRequest request, HttpServletResponse response, Usuario logado, boolean edicao)
            throws ServletException, IOException {
        // valores digitados: se houver erro, voltam para o formulario
        String[] campos = {"txtid", "txtnome", "txtcpf", "txtnascimento", "txtcontato", "txtcep",
            "txtintolerancia", "txtmetodo", "txtqueixa", "txtplano", "txtcids", "txtexames"};
        Map<String, String> v = new HashMap<String, String>();
        for (String campo : campos) {
            String valor = request.getParameter(campo);
            v.put(campo, valor == null ? "" : valor);
        }

        int id = edicao ? Validacao.inteiro(v.get("txtid")) : 0;
        String nome = Validacao.limpar(v.get("txtnome"));
        String cpf = Validacao.soDigitos(v.get("txtcpf"));
        String contato = Validacao.soDigitos(v.get("txtcontato"));
        String cep = Validacao.soDigitos(v.get("txtcep"));
        LocalDate nascimento = Validacao.data(v.get("txtnascimento"));

        List<String> erros = new ArrayList<String>();
        if (nome.isEmpty() || nome.length() > 100) {
            erros.add("Informe o nome do paciente (até 100 caracteres).");
        }
        boolean cpfOk = Validacao.cpfValido(cpf);
        if (!cpfOk) {
            erros.add("CPF inválido.");
        }
        if (nascimento == null || nascimento.isAfter(LocalDate.now()) || nascimento.getYear() < 1900) {
            erros.add("Informe uma data de nascimento válida.");
        }
        if (contato.length() < 10 || contato.length() > 11) {
            erros.add("O contato deve ter DDD e número (10 ou 11 dígitos).");
        }
        if (cep.length() != 8) {
            erros.add("O CEP deve ter 8 números.");
        }
        // campos da ficha: todos opcionais, mas o banco aceita no maximo 100 caracteres
        String[][] camposFicha = {
            {"txtintolerancia", "Intolerância a medicamento"}, {"txtmetodo", "Método de tratamento"},
            {"txtqueixa", "Queixa principal"}, {"txtplano", "Plano terapêutico"}};
        for (String[] campo : camposFicha) {
            if (Validacao.limpar(v.get(campo[0])).length() > 100) {
                erros.add(campo[1] + ": no máximo 100 caracteres.");
            }
        }
        // um exame por linha
        List<String> exames = new ArrayList<String>();
        for (String linha : v.get("txtexames").split("\\R")) {
            String item = linha.trim();
            if (!item.isEmpty()) {
                exames.add(item);
            }
        }
        if (exames.size() > 20) {
            erros.add("Informe no máximo 20 exames.");
        }
        for (String item : exames) {
            if (item.length() > 100) {
                erros.add("Cada exame pode ter no máximo 100 caracteres.");
                break;
            }
        }
        // CIDs separados por virgula; aceita com ou sem ponto (M54.5 vira M545)
        Set<String> cids = new LinkedHashSet<String>();
        for (String parte : Validacao.limpar(v.get("txtcids")).split("[,;\\s]+")) {
            String codigo = parte.replace(".", "").toUpperCase();
            if (codigo.isEmpty()) {
                continue;
            }
            if (Validacao.cidValido(codigo)) {
                cids.add(codigo);
            } else {
                erros.add("CID inválido: " + parte + ". Use o formato M54 ou M54.5.");
            }
        }
        if (cids.size() > 10) {
            erros.add("Informe no máximo 10 CIDs.");
        }

        try {
            PacienteDAO pdao = new PacienteDAO();
            Paciente p = new Paciente();
            p.setIdPaciente(id);
            p.setIdUsuario(logado.getId());
            p.setCpf(cpf);

            // na edicao, o paciente precisa ser do usuario logado
            if (edicao && pdao.consultarById(p).getIdPaciente() == 0) {
                naoEncontrado(request, response);
                return;
            }
            if (cpfOk && pdao.existeCpf(p)) {
                erros.add("Já existe um paciente cadastrado com esse CPF.");
            }
            if (!erros.isEmpty()) {
                request.setAttribute("erros", erros);
                request.setAttribute("v", v);
                request.setAttribute("edicao", edicao);
                request.getRequestDispatcher("pacienteform.jsp").forward(request, response);
                return;
            }

            // 1. paciente
            p.setNome(nome);
            p.setDataNascimento(nascimento.toString());
            p.setContato(contato);
            p.setCep(cep);
            if (edicao) {
                pdao.atualizar(p);
            } else {
                pdao.cadastrar(p);
                p = pdao.consultarByCpf(p);              // busca o idPaciente que o banco gerou
                id = p.getIdPaciente();
            }

            // 2. ficha (se o paciente ainda nao tem, cria)
            FichaDAO fdao = new FichaDAO();
            Ficha f = new Ficha();
            f.setIdPaciente(id);
            f.setIntolerancia(Validacao.nuloSeVazio(v.get("txtintolerancia")));
            f.setMetodoTratamento(Validacao.nuloSeVazio(v.get("txtmetodo")));
            f.setQueixaPrincipal(Validacao.nuloSeVazio(v.get("txtqueixa")));
            f.setPlanoTerapeutico(Validacao.nuloSeVazio(v.get("txtplano")));
            Ficha existente = fdao.consultarByPaciente(f);
            if (existente.getIdFicha() == 0) {
                fdao.cadastrar(f);
                existente = fdao.consultarByPaciente(f); // busca o idFicha que o banco gerou
            } else {
                f.setIdFicha(existente.getIdFicha());
                fdao.atualizar(f);
            }
            int idFicha = existente.getIdFicha();

            // 3. exames: apaga os antigos e grava os da tela
            ExameComplementarDAO edao = new ExameComplementarDAO();
            Exame_Complementar antigos = new Exame_Complementar();
            antigos.setIdFicha(idFicha);
            edao.deletarByFicha(antigos);
            for (String item : exames) {
                Exame_Complementar e = new Exame_Complementar();
                e.setIdFicha(idFicha);
                e.setExame(item);
                edao.cadastrar(e);
            }

            // 4. CIDs: desliga os antigos e liga os da tela (o codigo novo entra no catalogo)
            CIDDAO cdao = new CIDDAO();
            CID antigosCid = new CID();
            antigosCid.setIdFicha(idFicha);
            cdao.desvincularByFicha(antigosCid);
            for (String codigo : cids) {
                CID c = new CID();
                c.setCID(codigo);
                CID noCatalogo = cdao.consultarByCodigo(c);
                if (noCatalogo.getIdCID() == 0) {
                    cdao.cadastrar(c);
                    noCatalogo = cdao.consultarByCodigo(c);
                }
                noCatalogo.setIdFicha(idFicha);
                cdao.vincular(noCatalogo);
            }

            response.sendRedirect("controle_paciente?op=CONSULTAR+BY+ID&txtid=" + id + "&msg=paciente_salvo");
        } catch (ClassNotFoundException | SQLException ex) {
            System.out.println("Erro ClassNotFound: " + ex.getMessage());
            request.setAttribute("message", edicao ? "Atualizar" : "Cadastrar");
            request.getRequestDispatcher("erro.jsp").forward(request, response);
        }
    }

    // Busca a ficha do paciente ja com a lista de exames e de CIDs preenchida.
    // Se o paciente nao tem ficha, volta uma ficha vazia (idFicha = 0).
    private Ficha carregarFicha(int idPaciente) throws ClassNotFoundException, SQLException {
        Ficha filtro = new Ficha();
        filtro.setIdPaciente(idPaciente);
        Ficha ficha = new FichaDAO().consultarByPaciente(filtro);
        if (ficha.getIdFicha() != 0) {
            Exame_Complementar fe = new Exame_Complementar();
            fe.setIdFicha(ficha.getIdFicha());
            for (Exame_Complementar e : new ExameComplementarDAO().consultarByFicha(fe)) {
                ficha.addListExame(e);
            }
            CID fc = new CID();
            fc.setIdFicha(ficha.getIdFicha());
            for (CID c : new CIDDAO().consultarByFicha(fc)) {
                ficha.addListCID(c);
            }
        }
        return ficha;
    }

    private void naoEncontrado(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("titulo", "Paciente não encontrado");
        request.setAttribute("detalhe", "Esse paciente não existe ou não é seu.");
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
        return "CRUD de paciente e ficha";
    }
}
