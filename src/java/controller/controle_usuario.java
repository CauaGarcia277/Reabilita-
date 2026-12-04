package controller;

import DAO.RelatorioDAO;
import DAO.UsuarioDAO;
import java.io.IOException;
import java.sql.SQLException;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Relatorio;
import model.Usuario;
import util.Formato;
import util.Validacao;

/**
 * Login, cadastro da conta, tela inicial (painel), sair e "Minha conta".
 * Todos os formularios enviam o campo "op" (o botao clicado), como no controle_produto.
 */
@WebServlet(name = "controle_usuario", urlPatterns = {"/controle_usuario"})
public class controle_usuario extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");           // para acentos dos formularios POST
        response.setContentType("text/html;charset=UTF-8");

        String op = request.getParameter("op");
        if (op == null) {
            op = "";
        }
        UsuarioDAO udao = new UsuarioDAO();
        Usuario u = new Usuario();
        HttpSession sessao = request.getSession(false);
        Usuario logado = sessao == null ? null : (Usuario) sessao.getAttribute("usuario");

        // as operacoes abaixo so podem ser feitas por quem esta logado
        boolean precisaLogin = op.equals("INICIO") || op.equals("SAIR") || op.equals("CONTA")
                || op.equals("EFETIVAR ATUALIZACAO") || op.equals("DELETAR");
        if (precisaLogin && logado == null) {
            response.sendRedirect("index.html");
            return;
        }
        // entrar, cadastrar, sair, atualizar e deletar so por formulario (POST), nunca por link
        boolean mudaDados = op.equals("ENTRAR") || op.equals("CADASTRAR") || op.equals("SAIR")
                || op.equals("EFETIVAR ATUALIZACAO") || op.equals("DELETAR");
        if (mudaDados && !"POST".equals(request.getMethod())) {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }

        if (op.equals("ENTRAR")) {
            String login = Validacao.limpar(request.getParameter("txtlogin"));
            String senha = request.getParameter("txtsenha");
            if (senha == null) {
                senha = "";
            }
            List<String> erros = new ArrayList<String>();
            if (login.isEmpty() || senha.isEmpty()) {
                erros.add("Preencha o usuário e a senha.");
            } else {
                u.setUserLogin(login);
                try {
                    u = udao.consultarByLogin(u);
                } catch (ClassNotFoundException | SQLException ex) {
                    System.out.println("Erro ClassNotFound: " + ex.getMessage());
                    request.setAttribute("message", "Entrar");
                    request.getRequestDispatcher("erro.jsp").forward(request, response);
                    return;
                }
                // o DAO devolve um Usuario vazio quando nao encontra ninguem
                if (u.getUserLogin() == null || !senha.equals(u.getSenha())) {
                    erros.add("Usuário ou senha incorretos.");
                }
            }
            if (erros.isEmpty()) {
                iniciarSessao(request, u);
                response.sendRedirect("controle_usuario?op=INICIO");
            } else {
                request.setAttribute("erros", erros);
                request.setAttribute("txtlogin", login);
                request.getRequestDispatcher("login.jsp").forward(request, response);
            }

        } else if (op.equals("TELA CADASTRO")) {
            request.getRequestDispatcher("cadastro.jsp").forward(request, response);

        } else if (op.equals("CADASTRAR")) {
            String login = Validacao.limpar(request.getParameter("txtlogin"));
            String senha = Validacao.limpar(request.getParameter("txtsenha"));
            String confirmar = Validacao.limpar(request.getParameter("txtconfirmar"));
            u.setUserLogin(login);
            List<String> erros = new ArrayList<String>();
            try {
                if (!login.matches("[A-Za-z0-9._-]{3,50}")) {
                    erros.add("O usuário deve ter de 3 a 50 caracteres: letras, números, ponto, traço ou sublinhado.");
                }
                if (senha.length() < 6 || senha.length() > 20) {
                    erros.add("A senha deve ter de 6 a 20 caracteres.");
                }
                if (!senha.equals(confirmar)) {
                    erros.add("A confirmação não é igual à senha.");
                }
                if (erros.isEmpty() && udao.existeLogin(u)) {
                    erros.add("Esse usuário já existe. Escolha outro.");
                }
                if (erros.isEmpty()) {
                    u.setSenha(senha);
                    udao.cadastrar(u);
                    u = udao.consultarByLogin(u);        // busca o id que o banco gerou
                    iniciarSessao(request, u);
                    response.sendRedirect("controle_usuario?op=INICIO");
                    return;
                }
            } catch (ClassNotFoundException | SQLException ex) {
                System.out.println("Erro ClassNotFound: " + ex.getMessage());
                request.setAttribute("message", "Cadastrar");
                request.getRequestDispatcher("erro.jsp").forward(request, response);
                return;
            }
            request.setAttribute("erros", erros);
            request.setAttribute("txtlogin", login);
            request.getRequestDispatcher("cadastro.jsp").forward(request, response);

        } else if (op.equals("INICIO")) {
            YearMonth mes = YearMonth.now();
            Relatorio filtro = new Relatorio();
            filtro.setIdUsuario(logado.getId());
            filtro.setMes(mes.toString());
            try {
                Relatorio rel = new RelatorioDAO().consultarMes(filtro);
                request.setAttribute("rel", rel);
                request.setAttribute("mes", mes);
                request.getRequestDispatcher("inicio.jsp").forward(request, response);
            } catch (ClassNotFoundException | SQLException ex) {
                System.out.println("Erro ClassNotFound: " + ex.getMessage());
                request.setAttribute("message", "Carregar o painel");
                request.getRequestDispatcher("erro.jsp").forward(request, response);
            }

        } else if (op.equals("SAIR")) {
            request.getSession().invalidate();
            response.sendRedirect("index.html");

        } else if (op.equals("CONTA")) {
            request.setAttribute("txtlogin", logado.getUserLogin());
            request.setAttribute("aviso", Formato.textoAviso(request.getParameter("msg")));
            request.getRequestDispatcher("conta.jsp").forward(request, response);

        } else if (op.equals("EFETIVAR ATUALIZACAO")) {
            String login = Validacao.limpar(request.getParameter("txtlogin"));
            String senhaAtual = request.getParameter("txtsenhaatual");
            String novaSenha = Validacao.limpar(request.getParameter("txtnovasenha"));
            String confirmar = Validacao.limpar(request.getParameter("txtconfirmar"));
            if (senhaAtual == null) {
                senhaAtual = "";
            }
            List<String> erros = new ArrayList<String>();
            try {
                u.setId(logado.getId());
                Usuario noBanco = udao.consultarById(u);
                if (!senhaAtual.equals(noBanco.getSenha())) {
                    erros.add("A senha atual está incorreta.");
                }
                u.setUserLogin(login);
                if (!login.matches("[A-Za-z0-9._-]{3,50}")) {
                    erros.add("O usuário deve ter de 3 a 50 caracteres: letras, números, ponto, traço ou sublinhado.");
                } else if (udao.existeLogin(u)) {
                    erros.add("Esse usuário já está em uso.");
                }
                // a senha nova e opcional: vazia significa manter a atual
                if (!novaSenha.isEmpty()) {
                    if (novaSenha.length() < 6 || novaSenha.length() > 20) {
                        erros.add("A nova senha deve ter de 6 a 20 caracteres.");
                    }
                    if (!novaSenha.equals(confirmar)) {
                        erros.add("A confirmação não é igual à nova senha.");
                    }
                }
                if (erros.isEmpty()) {
                    noBanco.setUserLogin(login);
                    if (!novaSenha.isEmpty()) {
                        noBanco.setSenha(novaSenha);
                    }
                    udao.atualizar(noBanco);
                    logado.setUserLogin(login);          // atualiza o nome mostrado no menu
                    response.sendRedirect("controle_usuario?op=CONTA&msg=conta_atualizada");
                    return;
                }
            } catch (ClassNotFoundException | SQLException ex) {
                System.out.println("Erro ClassNotFound: " + ex.getMessage());
                request.setAttribute("message", "Atualizar");
                request.getRequestDispatcher("erro.jsp").forward(request, response);
                return;
            }
            request.setAttribute("errosAlterar", erros);
            request.setAttribute("txtlogin", login);
            request.getRequestDispatcher("conta.jsp").forward(request, response);

        } else if (op.equals("DELETAR")) {
            String senha = request.getParameter("txtsenha");
            if (senha == null) {
                senha = "";
            }
            try {
                u.setId(logado.getId());
                Usuario noBanco = udao.consultarById(u);
                if (!senha.equals(noBanco.getSenha())) {
                    List<String> erros = new ArrayList<String>();
                    erros.add("Senha incorreta. A conta não foi excluída.");
                    request.setAttribute("errosExcluir", erros);
                    request.setAttribute("txtlogin", logado.getUserLogin());
                    request.getRequestDispatcher("conta.jsp").forward(request, response);
                    return;
                }
                udao.deletar(noBanco);                   // o CASCADE apaga pacientes, fichas e sessoes
                request.getSession().invalidate();
                response.sendRedirect("index.html");
            } catch (ClassNotFoundException | SQLException ex) {
                System.out.println("Erro ClassNotFound: " + ex.getMessage());
                request.setAttribute("message", "Deletar");
                request.getRequestDispatcher("erro.jsp").forward(request, response);
            }

        } else {
            // sem op (ex.: index.html): quem ja esta logado vai para o painel, os outros para o login
            if (logado != null) {
                response.sendRedirect("controle_usuario?op=INICIO");
            } else {
                request.getRequestDispatcher("login.jsp").forward(request, response);
            }
        }
    }

    // Guarda o usuario na sessao (e a senha nao precisa ficar la). Sessao nova a cada login.
    private void iniciarSessao(HttpServletRequest request, Usuario u) {
        HttpSession antiga = request.getSession(false);
        if (antiga != null) {
            antiga.invalidate();
        }
        u.setSenha(null);
        HttpSession sessao = request.getSession(true);
        sessao.setMaxInactiveInterval(2 * 60 * 60);      // duas horas
        sessao.setAttribute("usuario", u);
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
        return "Login, cadastro e conta do usuario";
    }
}
