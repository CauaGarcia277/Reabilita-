<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List, util.Formato"%>
<%
    String txtlogin = (String) request.getAttribute("txtlogin");
    String aviso = (String) request.getAttribute("aviso");
    List<String> errosAlterar = (List<String>) request.getAttribute("errosAlterar");
    List<String> errosExcluir = (List<String>) request.getAttribute("errosExcluir");
    if (txtlogin == null) {
        response.sendRedirect("controle_usuario?op=CONTA");
        return;
    }
    String titulo = "Minha conta";
    String ativo = "conta";
%>
<%@include file="/WEB-INF/jspf/cabecalho.jspf"%>
<div class="cabecalho-pagina"><h1>Minha conta</h1></div>
<%if (aviso != null && !aviso.isEmpty()) {%>
<p class="alerta-ok" role="status"><%=aviso%></p>
<%}%>

<form class="cartao formulario" method="post" action="controle_usuario">
    <h2 class="titulo-secao">Alterar dados</h2>
    <%if (errosAlterar != null && !errosAlterar.isEmpty()) {%>
    <ul class="alerta-erro" role="alert">
        <%for (String erro : errosAlterar) {%>
        <li><%=Formato.escapar(erro)%></li>
        <%}%>
    </ul>
    <%}%>
    <div class="campo">
        <label for="txtlogin">Usuário</label>
        <input type="text" id="txtlogin" name="txtlogin" value="<%=Formato.escapar(txtlogin)%>" required maxlength="50" autocomplete="username">
    </div>
    <div class="campo">
        <label for="txtsenhaatual">Senha atual</label>
        <input type="password" id="txtsenhaatual" name="txtsenhaatual" required autocomplete="current-password">
    </div>
    <div class="campo">
        <label for="txtnovasenha">Nova senha (opcional)</label>
        <input type="password" id="txtnovasenha" name="txtnovasenha" minlength="6" maxlength="20" autocomplete="new-password">
    </div>
    <div class="campo">
        <label for="txtconfirmar">Confirmar nova senha</label>
        <input type="password" id="txtconfirmar" name="txtconfirmar" maxlength="20" autocomplete="new-password">
    </div>
    <p class="dica campo-cheio">Deixe a nova senha em branco para manter a atual.</p>
    <div class="barra-acoes-form"><button type="submit" name="op" value="EFETIVAR ATUALIZACAO" class="botao">Salvar alterações</button></div>
</form>

<form class="cartao formulario" method="post" action="controle_usuario"
      data-confirmar="Excluir a conta e todos os pacientes, fichas e sessões? Não dá para desfazer.">
    <h2 class="titulo-secao">Excluir conta</h2>
    <p class="dica campo-cheio">Apaga seu acesso e todos os seus pacientes, fichas e sessões.</p>
    <%if (errosExcluir != null && !errosExcluir.isEmpty()) {%>
    <ul class="alerta-erro" role="alert">
        <%for (String erro : errosExcluir) {%>
        <li><%=Formato.escapar(erro)%></li>
        <%}%>
    </ul>
    <%}%>
    <div class="campo">
        <label for="txtsenha">Senha atual</label>
        <input type="password" id="txtsenha" name="txtsenha" required autocomplete="current-password">
    </div>
    <div class="barra-acoes-form"><button type="submit" name="op" value="DELETAR" class="botao botao-perigo">Excluir minha conta</button></div>
</form>
<%@include file="/WEB-INF/jspf/rodape.jspf"%>
