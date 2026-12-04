<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List, model.CID, model.Exame_Complementar, model.Ficha, model.Paciente, model.Sessao, util.Formato"%>
<%!
    // um dado da lista de dados (rotulo + valor, ou um traco se estiver vazio)
    private String dado(String rotulo, String valor) {
        return "<div><dt>" + rotulo + "</dt><dd>" + util.Formato.ouTraco(valor) + "</dd></div>";
    }
%>
<%
    Paciente p = (Paciente) request.getAttribute("p");
    Ficha ficha = (Ficha) request.getAttribute("ficha");
    List<Sessao> lsessoes = (List<Sessao>) request.getAttribute("lsessoes");
    String aviso = (String) request.getAttribute("aviso");
    if (p == null || ficha == null || lsessoes == null) {
        response.sendRedirect("controle_paciente?op=CONSULTAR+TODOS");
        return;
    }
    String titulo = p.getNome();
    String ativo = "pacientes";
    String id = String.valueOf(p.getIdPaciente());
%>
<%@include file="/WEB-INF/jspf/cabecalho.jspf"%>
<%if (aviso != null && !aviso.isEmpty()) {%>
<p class="alerta-ok" role="status"><%=aviso%></p>
<%}%>
<div class="cabecalho-pagina">
    <h1><%=Formato.escapar(p.getNome())%></h1>
    <div class="acoes">
        <a class="botao botao-secundario" href="controle_paciente?op=ATUALIZAR&amp;txtid=<%=id%>">Editar</a>
        <form method="post" action="controle_paciente" class="form-linha"
              data-confirmar="Excluir este paciente, a ficha e todas as sessões? Não dá para desfazer.">
            <input type="hidden" name="txtid" value="<%=id%>">
            <button type="submit" name="op" value="DELETAR" class="botao botao-perigo">Excluir paciente</button>
        </form>
    </div>
</div>

<section class="cartao">
    <h2>Dados do paciente</h2>
    <dl class="dados">
        <%=dado("CPF", Formato.cpf(p.getCpf()))%>
        <%=dado("Nascimento", Formato.data(p.getDataNascimento()))%>
        <%=dado("Contato", Formato.telefone(p.getContato()))%>
        <%=dado("CEP", Formato.cep(p.getCep()))%>
    </dl>
</section>

<section class="cartao">
    <h2>Ficha de avaliação</h2>
    <%if (ficha.getIdFicha() == 0) {%>
    <p class="vazio">Este paciente não tem ficha.</p>
    <a class="botao botao-secundario" href="controle_paciente?op=ATUALIZAR&amp;txtid=<%=id%>">Preencher ficha</a>
    <%} else {%>
    <dl class="dados">
        <%=dado("Intolerância a medicamento", ficha.getIntolerancia())%>
        <%=dado("Método de tratamento", ficha.getMetodoTratamento())%>
        <%=dado("Queixa principal", ficha.getQueixaPrincipal())%>
        <%=dado("Plano terapêutico", ficha.getPlanoTerapeutico())%>
    </dl>
    <h3>CID</h3>
    <%if (ficha.getListCID().isEmpty()) {%>
    <p class="vazio">Nenhum CID informado.</p>
    <%} else {%>
    <p>
        <%for (CID c : ficha.getListCID()) {%>
        <span class="selo selo-cinza"><%=Formato.escapar(c.getCID())%></span>
        <%}%>
    </p>
    <%}%>
    <h3>Exames complementares</h3>
    <%if (ficha.getListExame().isEmpty()) {%>
    <p class="vazio">Nenhum exame informado.</p>
    <%} else {%>
    <ul>
        <%for (Exame_Complementar e : ficha.getListExame()) {%>
        <li><%=Formato.escapar(e.getExame())%></li>
        <%}%>
    </ul>
    <%}%>
    <div class="acoes">
        <form method="post" action="controle_paciente" class="form-linha"
              data-confirmar="Excluir a ficha deste paciente? O paciente e as sessões continuam cadastrados.">
            <input type="hidden" name="txtid" value="<%=id%>">
            <button type="submit" name="op" value="DELETAR FICHA" class="botao botao-perigo botao-pequeno">Excluir ficha</button>
        </form>
    </div>
    <%}%>
</section>

<section class="cartao">
    <h2>Sessões</h2>
    <div class="acoes acoes-topo">
        <a class="botao" href="controle_sessao?op=NOVA&amp;txtidpaciente=<%=id%>">Nova sessão</a>
        <form method="post" action="controle_sessao" class="form-linha">
            <input type="hidden" name="op" value="GERAR">
            <input type="hidden" name="txtidpaciente" value="<%=id%>">
            <label for="txtquantidade">Gerar sessões</label>
            <input type="number" id="txtquantidade" name="txtquantidade" min="1" max="30" value="10" class="campo-numero">
            <button type="submit" class="botao botao-secundario">Gerar</button>
        </form>
    </div>
    <%if (lsessoes.isEmpty()) {%>
    <p class="vazio">Nenhuma sessão registrada.</p>
    <%} else {%>
    <div class="tabela-rolagem">
        <table>
            <thead><tr><th>Nº</th><th>Data</th><th>Situação</th><th>Evolução</th><th>Lucro</th><th>Ações</th></tr></thead>
            <tbody>
                <%for (Sessao s : lsessoes) {%>
                <tr>
                    <td><%=s.getNumeroSessao()%></td>
                    <td><%=Formato.data(s.getDataSessao())%></td>
                    <td><%=Formato.seloStatus(s.getStatus())%></td>
                    <td><%=Formato.seloProgresso(s.getProgresso())%></td>
                    <td><%=Formato.dinheiro(s.getLucro())%></td>
                    <td>
                        <div class="acoes">
                            <a class="botao botao-secundario botao-pequeno" href="controle_sessao?op=ATUALIZAR&amp;txtid=<%=s.getIdSessao()%>">Editar</a>
                            <form method="post" action="controle_sessao" class="form-linha" data-confirmar="Excluir esta sessão?">
                                <input type="hidden" name="txtid" value="<%=s.getIdSessao()%>">
                                <button type="submit" name="op" value="DELETAR" class="botao botao-perigo botao-pequeno">Excluir</button>
                            </form>
                        </div>
                    </td>
                </tr>
                <%}%>
            </tbody>
        </table>
    </div>
    <%}%>
</section>
<%@include file="/WEB-INF/jspf/rodape.jspf"%>
