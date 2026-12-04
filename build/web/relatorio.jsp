<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.time.YearMonth, java.util.List, java.util.Locale, model.Relatorio, util.Formato"%>
<%!
    // diferenca entre dois valores em dinheiro: +R$ 50,00, −R$ 20,00 ou "igual"
    private String diferencaDinheiro(double atual, double anterior) {
        double diff = Math.round((atual - anterior) * 100) / 100.0;
        if (diff == 0) {
            return "igual";
        }
        return (diff > 0 ? "+" : "−") + util.Formato.dinheiro(Math.abs(diff));
    }

    // diferenca entre dois numeros inteiros: +3, −2 ou "igual"
    private String diferencaNumero(int diff) {
        if (diff == 0) {
            return "igual";
        }
        return (diff > 0 ? "+" : "−") + Math.abs(diff);
    }

    // numero com ponto decimal, como o HTML exige no <meter>
    private String decimal(double valor) {
        return String.format(java.util.Locale.US, "%.2f", valor);
    }
%>
<%
    YearMonth mes = (YearMonth) request.getAttribute("mes");
    Relatorio atual = (Relatorio) request.getAttribute("atual");
    Relatorio anterior = (Relatorio) request.getAttribute("anterior");
    List<Relatorio> serie = (List<Relatorio>) request.getAttribute("serie");
    if (mes == null || atual == null || anterior == null || serie == null) {
        response.sendRedirect("controle_relatorio");
        return;
    }
    String titulo = "Relatório";
    String ativo = "relatorio";
    int total = Math.max(1, atual.getSessoesRealizadas());
    double maior = 1;
    for (Relatorio r : serie) {
        if (r.getLucro() > maior) {
            maior = r.getLucro();
        }
    }
%>
<%@include file="/WEB-INF/jspf/cabecalho.jspf"%>
<div class="cabecalho-pagina"><h1>Relatório de <%=Formato.mes(mes)%></h1></div>
<form class="busca" method="get" action="controle_relatorio">
    <label for="txtmes" class="rotulo-inline">Mês</label>
    <input type="month" id="txtmes" name="txtmes" value="<%=mes%>" required>
    <button type="submit" class="botao botao-secundario">Ver</button>
</form>

<section class="grade-numeros">
    <div class="numero"><strong><%=Formato.dinheiro(atual.getLucro())%></strong><span>Lucro no mês</span></div>
    <div class="numero"><strong><%=atual.getSessoesRealizadas()%></strong><span>Sessões realizadas</span></div>
    <div class="numero"><strong><%=atual.getSessoesDesmarcadas()%></strong><span>Sessões desmarcadas</span></div>
    <div class="numero"><strong><%=atual.getPacientesAtendidos()%></strong><span>Pacientes atendidos</span></div>
    <div class="numero"><strong><%=atual.getPacientesDesmarcaram()%></strong><span>Pacientes que desmarcaram</span></div>
</section>

<section class="cartao">
    <h2>Evolução nas sessões realizadas</h2>
    <div class="linha-barra"><span>Muito avanço (verde)</span><meter min="0" max="<%=total%>" value="<%=atual.getProgressoVerde()%>"></meter><span><%=atual.getProgressoVerde()%></span></div>
    <div class="linha-barra"><span>Avanço limitado (amarelo)</span><meter min="0" max="<%=total%>" value="<%=atual.getProgressoAmarelo()%>"></meter><span><%=atual.getProgressoAmarelo()%></span></div>
    <div class="linha-barra"><span>Merece atenção (vermelho)</span><meter min="0" max="<%=total%>" value="<%=atual.getProgressoVermelho()%>"></meter><span><%=atual.getProgressoVermelho()%></span></div>
</section>

<section class="cartao">
    <h2>Comparação com <%=Formato.mes(mes.minusMonths(1))%></h2>
    <div class="tabela-rolagem">
        <table>
            <thead>
                <tr><th></th><th><%=Formato.mesCurto(mes)%></th><th><%=Formato.mesCurto(mes.minusMonths(1))%></th><th>Diferença</th></tr>
            </thead>
            <tbody>
                <tr>
                    <td>Lucro</td>
                    <td><%=Formato.dinheiro(atual.getLucro())%></td>
                    <td><%=Formato.dinheiro(anterior.getLucro())%></td>
                    <td><%=diferencaDinheiro(atual.getLucro(), anterior.getLucro())%></td>
                </tr>
                <tr>
                    <td>Sessões realizadas</td>
                    <td><%=atual.getSessoesRealizadas()%></td>
                    <td><%=anterior.getSessoesRealizadas()%></td>
                    <td><%=diferencaNumero(atual.getSessoesRealizadas() - anterior.getSessoesRealizadas())%></td>
                </tr>
                <tr>
                    <td>Sessões desmarcadas</td>
                    <td><%=atual.getSessoesDesmarcadas()%></td>
                    <td><%=anterior.getSessoesDesmarcadas()%></td>
                    <td><%=diferencaNumero(atual.getSessoesDesmarcadas() - anterior.getSessoesDesmarcadas())%></td>
                </tr>
            </tbody>
        </table>
    </div>
</section>

<section class="cartao">
    <h2>Lucro dos últimos 6 meses</h2>
    <%for (Relatorio r : serie) {%>
    <div class="linha-barra">
        <span><%=Formato.mesCurto(YearMonth.parse(r.getMes()))%></span>
        <meter min="0" max="<%=decimal(maior)%>" value="<%=decimal(r.getLucro())%>"></meter>
        <span><%=Formato.dinheiro(r.getLucro())%> · <%=r.getSessoesRealizadas()%> sessões</span>
    </div>
    <%}%>
</section>

<section class="cartao">
    <h2>Buscar paciente</h2>
    <form class="busca" method="get" action="controle_paciente">
        <input type="hidden" name="op" value="CONSULTAR TODOS">
        <input type="search" name="txtbusca" maxlength="100" placeholder="Nome ou CPF" aria-label="Buscar paciente">
        <button type="submit" class="botao botao-secundario">Buscar</button>
    </form>
</section>
<%@include file="/WEB-INF/jspf/rodape.jspf"%>
