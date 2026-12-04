<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List, model.Paciente, model.PacienteResumo, util.Formato"%>
<%
    List<PacienteResumo> lres = (List<PacienteResumo>) request.getAttribute("lres");
    String busca = (String) request.getAttribute("busca");
    String aviso = (String) request.getAttribute("aviso");
    if (lres == null) {
        response.sendRedirect("controle_paciente?op=CONSULTAR+TODOS");
        return;
    }
    if (busca == null) {
        busca = "";
    }
    String titulo = "Pacientes";
    String ativo = "pacientes";
%>
<%@include file="/WEB-INF/jspf/cabecalho.jspf"%>
<%if (aviso != null && !aviso.isEmpty()) {%>
<p class="alerta-ok" role="status"><%=aviso%></p>
<%}%>
<div class="cabecalho-pagina">
    <h1>Pacientes</h1>
    <a class="botao" href="controle_paciente?op=NOVO">Novo paciente</a>
</div>
<form class="busca" method="get" action="controle_paciente">
    <input type="hidden" name="op" value="CONSULTAR TODOS">
    <input type="search" name="txtbusca" value="<%=Formato.escapar(busca)%>" maxlength="100" placeholder="Buscar por nome ou CPF (só números)" aria-label="Buscar paciente">
    <button type="submit" class="botao botao-secundario">Buscar</button>
</form>
<section class="cartao">
    <%if (lres.isEmpty()) {%>
    <p class="vazio"><%=busca.isEmpty() ? "Nenhum paciente cadastrado ainda." : "Nenhum paciente encontrado para essa busca."%></p>
    <%} else {%>
    <div class="tabela-rolagem">
        <table>
            <thead><tr><th>Nome</th><th>CPF</th><th>Contato</th><th>Sessões</th><th>Última evolução</th></tr></thead>
            <tbody>
                <%for (PacienteResumo r : lres) {
                    Paciente p = r.getPaciente();%>
                <tr>
                    <td><a href="controle_paciente?op=CONSULTAR+BY+ID&amp;txtid=<%=p.getIdPaciente()%>"><%=Formato.escapar(p.getNome())%></a></td>
                    <td><%=Formato.escapar(Formato.cpf(p.getCpf()))%></td>
                    <td><%=Formato.escapar(Formato.telefone(p.getContato()))%></td>
                    <td><%=r.getSessoesRealizadas()%></td>
                    <td><%=Formato.seloProgresso(r.getUltimoProgresso())%></td>
                </tr>
                <%}%>
            </tbody>
        </table>
    </div>
    <%}%>
</section>
<%@include file="/WEB-INF/jspf/rodape.jspf"%>
