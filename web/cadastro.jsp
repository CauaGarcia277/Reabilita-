<%@page import="java.util.List, util.Formato"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    List<String> erros = (List<String>) request.getAttribute("erros");
    String txtlogin = (String) request.getAttribute("txtlogin");
%>
<!DOCTYPE html>
<html lang="pt-BR">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Criar conta | Reabilita</title>
        <link rel="stylesheet" href="css/style.css">
        <script src="js/app.js" defer></script>
    </head>
    <body>
        <main class="login-pagina">
            <section class="login-caixa">
                <h1>Criar conta</h1>
                <p class="subtitulo">Cadastro do fisioterapeuta.</p>
                <%if (erros != null && !erros.isEmpty()) {%>
                <ul class="alerta-erro" role="alert">
                    <%for (String erro : erros) {%>
                    <li><%=Formato.escapar(erro)%></li>
                    <%}%>
                </ul>
                <%}%>
                <form method="post" action="controle_usuario">
                    <div class="campo">
                        <label for="txtlogin">Usuário</label>
                        <input type="text" id="txtlogin" name="txtlogin" value="<%=Formato.escapar(txtlogin)%>" required maxlength="50" autocomplete="username" autofocus>
                    </div>
                    <div class="campo">
                        <label for="txtsenha">Senha</label>
                        <input type="password" id="txtsenha" name="txtsenha" required minlength="6" maxlength="20" autocomplete="new-password">
                    </div>
                    <div class="campo">
                        <label for="txtconfirmar">Confirmar senha</label>
                        <input type="password" id="txtconfirmar" name="txtconfirmar" required minlength="6" maxlength="20" autocomplete="new-password">
                    </div>
                    <button type="submit" name="op" value="CADASTRAR" class="botao botao-bloco">Criar conta</button>
                </form>
                <p class="rodape-caixa">Já tem conta? <a href="controle_usuario">Entrar</a></p>
            </section>
        </main>
    </body>
</html>
