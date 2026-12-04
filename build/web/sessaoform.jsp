<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List, java.util.Map, model.Paciente, model.Sessao, util.Formato"%>
<%
    // Formulario unico: serve para sessao nova (edicao = false) e para editar (edicao = true)
    Paciente p = (Paciente) request.getAttribute("p");
    Boolean edicaoAttr = (Boolean) request.getAttribute("edicao");
    Map<String, String> v = (Map<String, String>) request.getAttribute("v");
    List<String> erros = (List<String>) request.getAttribute("erros");
    if (p == null || edicaoAttr == null || v == null) {
        response.sendRedirect("controle_paciente?op=CONSULTAR+TODOS");
        return;
    }
    boolean edicao = edicaoAttr;
    String titulo = edicao ? "Editar sessão" : "Nova sessão";
    String ativo = "pacientes";
    String idPaciente = String.valueOf(p.getIdPaciente());
    String voltar = "controle_paciente?op=CONSULTAR+BY+ID&amp;txtid=" + idPaciente;

    String[][] situacoes = {
        {Sessao.AGENDADA, "Agendada"}, {Sessao.REALIZADA, "Realizada"}, {Sessao.DESMARCADA, "Desmarcada"}};
    String[][] progressos = {
        {"", "Ainda não avaliado"}, {Sessao.VERDE, "Verde: muito avanço"},
        {Sessao.AMARELO, "Amarelo: avanço limitado"}, {Sessao.VERMELHO, "Vermelho: merece atenção"}};
    String statusAtual = v.get("txtstatus") == null ? "" : v.get("txtstatus");
    String progressoAtual = v.get("txtprogresso") == null ? "" : v.get("txtprogresso");
%>
<%@include file="/WEB-INF/jspf/cabecalho.jspf"%>
<div class="cabecalho-pagina">
    <h1><%=titulo%></h1>
    <p class="subtitulo-pagina">Paciente: <%=Formato.escapar(p.getNome())%></p>
</div>
<%if (erros != null && !erros.isEmpty()) {%>
<ul class="alerta-erro" role="alert">
    <%for (String erro : erros) {%>
    <li><%=Formato.escapar(erro)%></li>
    <%}%>
</ul>
<%}%>
<form class="cartao formulario" method="post" action="controle_sessao">
    <input type="hidden" name="txtidpaciente" value="<%=idPaciente%>">
    <%if (edicao) {%>
    <input type="hidden" name="txtid" value="<%=Formato.escapar(v.get("txtid"))%>">
    <%}%>
    <div class="campo">
        <label for="txtnumero">Número da sessão</label>
        <input type="number" id="txtnumero" name="txtnumero" value="<%=Formato.escapar(v.get("txtnumero"))%>" required min="1" max="999">
    </div>
    <div class="campo">
        <label for="txtdata">Data</label>
        <input type="date" id="txtdata" name="txtdata" value="<%=Formato.escapar(v.get("txtdata"))%>">
    </div>
    <div class="campo">
        <label for="txtstatus">Situação</label>
        <select id="txtstatus" name="txtstatus">
            <%for (String[] o : situacoes) {%>
            <option value="<%=o[0]%>"<%=o[0].equals(statusAtual) ? " selected" : ""%>><%=o[1]%></option>
            <%}%>
        </select>
    </div>
    <div class="campo">
        <label for="txtprogresso">Progresso</label>
        <select id="txtprogresso" name="txtprogresso">
            <%for (String[] o : progressos) {%>
            <option value="<%=o[0]%>"<%=o[0].equals(progressoAtual) ? " selected" : ""%>><%=o[1]%></option>
            <%}%>
        </select>
    </div>
    <div class="campo">
        <label for="txtlucro">Lucro da sessão (R$)</label>
        <input type="text" id="txtlucro" name="txtlucro" value="<%=Formato.escapar(v.get("txtlucro"))%>" inputmode="decimal" maxlength="10" placeholder="150,00">
    </div>
    <div class="campo">
        <label for="txtobservacao">Observação</label>
        <input type="text" id="txtobservacao" name="txtobservacao" value="<%=Formato.escapar(v.get("txtobservacao"))%>" maxlength="100">
    </div>
    <div class="campo">
        <label for="txttratamento">Tratamento adicional</label>
        <input type="text" id="txttratamento" name="txttratamento" value="<%=Formato.escapar(v.get("txttratamento"))%>" maxlength="100">
    </div>
    <div class="campo">
        <label for="txtresposta">Resposta após o atendimento</label>
        <input type="text" id="txtresposta" name="txtresposta" value="<%=Formato.escapar(v.get("txtresposta"))%>" maxlength="100">
    </div>
    <div class="campo">
        <label for="txtplanejamento">Planejamento da próxima sessão</label>
        <input type="text" id="txtplanejamento" name="txtplanejamento" value="<%=Formato.escapar(v.get("txtplanejamento"))%>" maxlength="100">
    </div>
    <div class="barra-acoes-form">
        <button type="submit" name="op" value="<%=edicao ? "EFETIVAR ATUALIZACAO" : "CADASTRAR"%>" class="botao">Salvar</button>
        <a class="botao botao-secundario" href="<%=voltar%>">Cancelar</a>
    </div>
</form>
<%@include file="/WEB-INF/jspf/rodape.jspf"%>
