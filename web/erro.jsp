<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="util.Formato"%>
<%
    // "message" e o nome da operacao (como no erro.jsp do professor).
    // "titulo" e "detalhe" sao opcionais, para erros como "paciente nao encontrado".
    String msg = (String) request.getAttribute("message");
    String titulo = (String) request.getAttribute("titulo");
    String detalhe = (String) request.getAttribute("detalhe");
    if (titulo == null) {
        titulo = "Algo deu errado";
    }
    if (detalhe == null) {
        detalhe = msg == null ? "Não foi possível concluir a ação. Tente novamente."
                              : msg + " não realizado. Tente novamente.";
    }
%>
<!DOCTYPE html>
<html lang="pt-BR">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Falha na operação | Reabilita</title>
        <link rel="stylesheet" href="css/style.css">
    </head>
    <body>
        <main class="login-pagina">
            <section class="login-caixa">
                <h1><%=Formato.escapar(titulo)%></h1>
                <p class="subtitulo"><%=Formato.escapar(detalhe)%></p>
                <a class="botao" href="controle_usuario?op=INICIO">Voltar ao início</a>
            </section>
        </main>
    </body>
</html>
