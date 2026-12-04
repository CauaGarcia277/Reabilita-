package util;

import java.text.NumberFormat;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import model.Sessao;

/**
 * Deixa os dados bonitos para mostrar nas paginas JSP (data, dinheiro, CPF...)
 * e protege o HTML (escapar).
 */
public class Formato {

    private static final Locale BR = new Locale("pt", "BR");

    /**
     * Todo texto que vem do banco ou do usuario passa por aqui antes de ir para o HTML.
     * Sem isso, alguem poderia cadastrar um nome com codigo dentro (ataque XSS).
     */
    public static String escapar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }

    // texto do banco ou um traco quando esta vazio
    public static String ouTraco(String texto) {
        return texto == null || texto.isEmpty() ? "—" : escapar(texto);
    }

    // 150.5 vira R$ 150,50
    public static String dinheiro(double valor) {
        return NumberFormat.getCurrencyInstance(BR).format(valor);
    }

    // 150.5 vira 150,50 (para aparecer dentro de um campo de formulario)
    public static String numeroBR(double valor) {
        return String.format(BR, "%.2f", valor);
    }

    // 2026-11-15 vira 15/11/2026
    public static String data(String iso) {
        if (iso == null || iso.isEmpty()) {
            return "—";
        }
        try {
            return LocalDate.parse(iso).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        } catch (DateTimeException e) {
            return iso;
        }
    }

    public static String cpf(String cpf) {
        if (cpf == null || cpf.length() != 11) {
            return cpf == null ? "" : cpf;
        }
        return cpf.substring(0, 3) + "." + cpf.substring(3, 6) + "." + cpf.substring(6, 9) + "-" + cpf.substring(9);
    }

    public static String telefone(String tel) {
        if (tel == null) {
            return "";
        }
        tel = tel.trim();
        if (tel.length() == 11) {
            return "(" + tel.substring(0, 2) + ") " + tel.substring(2, 7) + "-" + tel.substring(7);
        }
        if (tel.length() == 10) {
            return "(" + tel.substring(0, 2) + ") " + tel.substring(2, 6) + "-" + tel.substring(6);
        }
        return tel;
    }

    // 12345678 vira 12345-678
    public static String cep(String cep) {
        if (cep == null) {
            return "";
        }
        cep = cep.trim();
        if (cep.length() == 8) {
            return cep.substring(0, 5) + "-" + cep.substring(5);
        }
        return cep;
    }

    // novembro de 2026
    public static String mes(YearMonth mes) {
        return mes.format(DateTimeFormatter.ofPattern("MMMM 'de' yyyy", BR));
    }

    // nov/2026
    public static String mesCurto(YearMonth mes) {
        return mes.format(DateTimeFormatter.ofPattern("MMM/yyyy", BR));
    }

    // selo colorido da evolucao (sempre com texto, nao so cor)
    public static String seloProgresso(String progresso) {
        if (Sessao.VERDE.equals(progresso)) {
            return "<span class=\"selo selo-verde\">Muito avanço</span>";
        }
        if (Sessao.AMARELO.equals(progresso)) {
            return "<span class=\"selo selo-amarelo\">Avanço limitado</span>";
        }
        if (Sessao.VERMELHO.equals(progresso)) {
            return "<span class=\"selo selo-vermelho\">Atenção</span>";
        }
        return "<span class=\"selo selo-cinza\">—</span>";
    }

    public static String seloStatus(String status) {
        if (Sessao.REALIZADA.equals(status)) {
            return "<span class=\"selo selo-verde\">Realizada</span>";
        }
        if (Sessao.DESMARCADA.equals(status)) {
            return "<span class=\"selo selo-vermelho\">Desmarcada</span>";
        }
        return "<span class=\"selo selo-cinza\">Agendada</span>";
    }

    // mensagem verde no topo da tela. O endereco leva so um codigo (msg=...), nunca o texto
    public static String textoAviso(String codigo) {
        if (codigo == null) {
            return "";
        }
        switch (codigo) {
            case "paciente_salvo":    return "Paciente salvo com sucesso.";
            case "paciente_excluido": return "Paciente excluído.";
            case "ficha_excluida":    return "Ficha excluída. O paciente continua cadastrado.";
            case "sessao_salva":      return "Sessão salva com sucesso.";
            case "sessao_excluida":   return "Sessão excluída.";
            case "sessoes_geradas":   return "Sessões criadas. Edite cada uma quando for atendendo.";
            case "conta_atualizada":  return "Seus dados foram atualizados.";
            default:                  return "";
        }
    }
}
