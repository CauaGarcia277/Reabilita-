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
        <title>Entrar | Reabilita</title>
        <link rel="stylesheet" href="css/style.css">
        <script src="js/app.js" defer></script>
    </head>
    <body>
        <main class="login-pagina">
            <section class="login-caixa">
                <h1>Reabilita</h1>
                <p class="subtitulo">Entre com seu usuário para continuar.</p>
                <%if (erros != null) {
                    for (String erro : erros) {%>
                <p class="alerta-erro" role="alert"><%=Formato.escapar(erro)%></p>
                <%  }
                }%>
                <form method="post" action="controle_usuario">
                    <div class="campo">
                        <label for="txtlogin">Usuário</label>
                        <input type="text" id="txtlogin" name="txtlogin" value="<%=Formato.escapar(txtlogin)%>" autocomplete="username" required autofocus>
                    </div>
                    <div class="campo">
                        <label for="txtsenha">Senha</label>
                        <input type="password" id="txtsenha" name="txtsenha" autocomplete="current-password" required>
                    </div>
                    <button type="submit" name="op" value="ENTRAR" class="botao botao-bloco">Entrar</button>
                </form>
                <p class="rodape-caixa">Primeiro acesso? <a href="controle_usuario?op=TELA+CADASTRO">Criar conta</a></p>
            </section>
        </main>
    </body>
</html>
