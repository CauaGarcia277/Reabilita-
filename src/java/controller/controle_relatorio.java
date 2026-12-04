package controller;

import DAO.RelatorioDAO;
import java.io.IOException;
import java.sql.SQLException;
import java.time.DateTimeException;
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
import util.Validacao;

/**
 * Relatorio mensal: lucro, sessoes, pacientes, evolucao e comparacao entre meses.
 * So consulta (nao grava nada).
 */
@WebServlet(name = "controle_relatorio", urlPatterns = {"/controle_relatorio"})
public class controle_relatorio extends HttpServlet {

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

        // mes escolhido no formulario (2026-11); se vier vazio ou errado, usa o mes atual
        YearMonth mes = YearMonth.now();
        String pedido = Validacao.limpar(request.getParameter("txtmes"));
        if (!pedido.isEmpty()) {
            try {
                mes = YearMonth.parse(pedido);
            } catch (DateTimeException e) {
                mes = YearMonth.now();
            }
        }

        RelatorioDAO rdao = new RelatorioDAO();
        try {
            // serie dos ultimos 6 meses, do mais antigo para o mais novo (o ultimo e o mes escolhido)
            List<Relatorio> serie = new ArrayList<Relatorio>();
            for (int i = 5; i >= 0; i--) {
                Relatorio filtro = new Relatorio();
                filtro.setIdUsuario(logado.getId());
                filtro.setMes(mes.minusMonths(i).toString());
                serie.add(rdao.consultarMes(filtro));
            }
            request.setAttribute("mes", mes);
            request.setAttribute("atual", serie.get(5));
            request.setAttribute("anterior", serie.get(4));
            request.setAttribute("serie", serie);
            request.getRequestDispatcher("relatorio.jsp").forward(request, response);
        } catch (ClassNotFoundException | SQLException ex) {
            System.out.println("Erro ClassNotFound: " + ex.getMessage());
            request.setAttribute("message", "Consultar relatório");
            request.getRequestDispatcher("erro.jsp").forward(request, response);
        }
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
        return "Relatorio mensal";
    }
}
