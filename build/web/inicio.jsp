<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.time.YearMonth, model.Relatorio, util.Formato"%>
<%
    Relatorio rel = (Relatorio) request.getAttribute("rel");
    YearMonth mes = (YearMonth) request.getAttribute("mes");
    if (rel == null || mes == null) {
        response.sendRedirect("controle_usuario?op=INICIO");
        return;
    }
    String titulo = "Início";
    String ativo = "inicio";
%>
<%@include file="/WEB-INF/jspf/cabecalho.jspf"%>
<section class="dashboard-boasvindas">
    <div class="dashboard-boasvindas-texto">
        <span class="dashboard-etiqueta">PAINEL DE CONTROLE</span>
        <h1>Olá, <%=Formato.escapar(usuarioLogado.getUserLogin())%>!</h1>
        <p>Bem-vindo ao seu espaço de gestão e acompanhamento da evolução dos pacientes.</p>
        <span class="dashboard-periodo"><%=Formato.mes(mes)%></span>
    </div>
    <div class="dashboard-ilustracao" aria-hidden="true">
        <span>🦴</span>
    </div>
</section>

<section class="dashboard-secao">
    <div class="dashboard-titulo">
        <div>
            <span class="dashboard-etiqueta">VISÃO GERAL</span>
            <h2>Resumo do atendimento</h2>
        </div>
        <span class="dashboard-mes"><%=Formato.mes(mes)%></span>
    </div>
    <div class="dashboard-indicadores">
        <article class="dashboard-indicador indicador-destaque">
            <div class="indicador-topo">
                <span class="indicador-icone">R$</span>
                <span class="indicador-legenda">FINANCEIRO</span>
            </div>
            <strong><%=Formato.dinheiro(rel.getLucro())%></strong>
            <p>Lucro no mês</p>
        </article>
        <article class="dashboard-indicador">
            <div class="indicador-topo">
                <span class="indicador-icone">✓</span>
                <span class="indicador-legenda">ATENDIMENTOS</span>
            </div>
            <strong><%=rel.getSessoesRealizadas()%></strong>
            <p>Sessões realizadas</p>
        </article>
        <article class="dashboard-indicador">
            <div class="indicador-topo">
                <span class="indicador-icone">↗</span>
                <span class="indicador-legenda">AGENDA</span>
            </div>
            <strong><%=rel.getSessoesDesmarcadas()%></strong>
            <p>Sessões desmarcadas</p>
        </article>
        <article class="dashboard-indicador">
            <div class="indicador-topo">
                <span class="indicador-icone">♡</span>
                <span class="indicador-legenda">PACIENTES</span>
            </div>
            <strong><%=rel.getPacientesAtendidos()%></strong>
            <p>Pacientes atendidos</p>
        </article>
    </div>
</section>

<section class="dashboard-secao dashboard-acessos">
    <div class="dashboard-titulo">
        <div>
            <span class="dashboard-etiqueta">NAVEGAÇÃO</span>
            <h2>Acesso rápido</h2>
            <p>Encontre facilmente as principais funções do sistema.</p>
        </div>
    </div>
    <div class="dashboard-atalhos">
        <a class="dashboard-atalho" href="controle_paciente?op=CONSULTAR+TODOS">
            <span class="atalho-icone">♧</span>
            <span class="atalho-conteudo">
                <strong>Pacientes</strong>
                <small>Consulte e acompanhe seus pacientes.</small>
            </span>
            <span class="atalho-seta">→</span>
        </a>
        <a class="dashboard-atalho" href="controle_paciente?op=NOVO">
            <span class="atalho-icone">＋</span>
            <span class="atalho-conteudo">
                <strong>Novo paciente</strong>
                <small>Cadastre um novo paciente e sua avaliação.</small>
            </span>
            <span class="atalho-seta">→</span>
        </a>
        <a class="dashboard-atalho" href="controle_relatorio">
            <span class="atalho-icone">▤</span>
            <span class="atalho-conteudo">
                <strong>Relatórios</strong>
                <small>Consulte resultados e evolução mensal.</small>
            </span>
            <span class="atalho-seta">→</span>
        </a>
        <a class="dashboard-atalho" href="controle_usuario?op=CONTA">
            <span class="atalho-icone">⚙</span>
            <span class="atalho-conteudo">
                <strong>Minha conta</strong>
                <small>Gerencie seus dados de acesso.</small>
            </span>
            <span class="atalho-seta">→</span>
        </a>
    </div>
</section>
<%@include file="/WEB-INF/jspf/rodape.jspf"%>
