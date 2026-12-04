<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List, java.util.Map, util.Formato"%>
<%
    // Formulario unico: serve para cadastrar (edicao = false) e para editar (edicao = true)
    Boolean edicaoAttr = (Boolean) request.getAttribute("edicao");
    Map<String, String> v = (Map<String, String>) request.getAttribute("v");
    List<String> erros = (List<String>) request.getAttribute("erros");
    if (edicaoAttr == null || v == null) {
        response.sendRedirect("controle_paciente?op=CONSULTAR+TODOS");
        return;
    }
    boolean edicao = edicaoAttr;
    String titulo = edicao ? "Editar paciente" : "Novo paciente";
    String ativo = "pacientes";
    String voltar = edicao ? "controle_paciente?op=CONSULTAR+BY+ID&amp;txtid=" + Formato.escapar(v.get("txtid"))
                           : "controle_paciente?op=CONSULTAR+TODOS";
%>
<%@include file="/WEB-INF/jspf/cabecalho.jspf"%>
<div class="cabecalho-pagina"><h1><%=titulo%></h1></div>
<%if (erros != null && !erros.isEmpty()) {%>
<ul class="alerta-erro" role="alert">
    <%for (String erro : erros) {%>
    <li><%=Formato.escapar(erro)%></li>
    <%}%>
</ul>
<%}%>
<form class="cartao formulario" method="post" action="controle_paciente">
    <%if (edicao) {%>
    <input type="hidden" name="txtid" value="<%=Formato.escapar(v.get("txtid"))%>">
    <%}%>
    <h2 class="titulo-secao">Dados do paciente</h2>
    <div class="campo">
        <label for="txtnome">Nome</label>
        <input type="text" id="txtnome" name="txtnome" value="<%=Formato.escapar(v.get("txtnome"))%>" required maxlength="100">
    </div>
    <div class="campo">
        <label for="txtcpf">CPF (só números)</label>
        <input type="text" id="txtcpf" name="txtcpf" value="<%=Formato.escapar(v.get("txtcpf"))%>" required inputmode="numeric" maxlength="14">
    </div>
    <div class="campo">
        <label for="txtnascimento">Data de nascimento</label>
        <input type="date" id="txtnascimento" name="txtnascimento" value="<%=Formato.escapar(v.get("txtnascimento"))%>" required>
    </div>
    <div class="campo">
        <label for="txtcontato">Contato (DDD + número)</label>
        <input type="text" id="txtcontato" name="txtcontato" value="<%=Formato.escapar(v.get("txtcontato"))%>" required inputmode="tel" maxlength="16">
    </div>
    <div class="campo">
        <label for="txtcep">CEP (só números)</label>
        <input type="text" id="txtcep" name="txtcep" value="<%=Formato.escapar(v.get("txtcep"))%>" required inputmode="numeric" maxlength="9">
    </div>

    <h2 class="titulo-secao">Ficha de avaliação</h2>
    <div class="campo">
        <label for="txtintolerancia">Intolerância a medicamento</label>
        <input type="text" id="txtintolerancia" name="txtintolerancia" value="<%=Formato.escapar(v.get("txtintolerancia"))%>" maxlength="100">
    </div>
    <div class="campo">
        <label for="txtmetodo">Método de tratamento</label>
        <input type="text" id="txtmetodo" name="txtmetodo" value="<%=Formato.escapar(v.get("txtmetodo"))%>" maxlength="100">
    </div>
    <div class="campo">
        <label for="txtqueixa">Queixa principal</label>
        <input type="text" id="txtqueixa" name="txtqueixa" value="<%=Formato.escapar(v.get("txtqueixa"))%>" maxlength="100">
    </div>
    <div class="campo">
        <label for="txtplano">Plano terapêutico e metas</label>
        <input type="text" id="txtplano" name="txtplano" value="<%=Formato.escapar(v.get("txtplano"))%>" maxlength="100">
    </div>
    <div class="campo">
        <label for="txtcids">CID (separe por vírgula, ex: M54, M25.5)</label>
        <input type="text" id="txtcids" name="txtcids" value="<%=Formato.escapar(v.get("txtcids"))%>" maxlength="120">
    </div>
    <div class="campo campo-cheio">
        <label for="txtexames">Exames complementares (um por linha)</label>
        <textarea id="txtexames" name="txtexames" rows="3"><%=Formato.escapar(v.get("txtexames"))%></textarea>
    </div>
    <div class="barra-acoes-form">
        <button type="submit" name="op" value="<%=edicao ? "EFETIVAR ATUALIZACAO" : "CADASTRAR"%>" class="botao">Salvar</button>
        <a class="botao botao-secundario" href="<%=voltar%>">Cancelar</a>
    </div>
</form>
<%@include file="/WEB-INF/jspf/rodape.jspf"%>
