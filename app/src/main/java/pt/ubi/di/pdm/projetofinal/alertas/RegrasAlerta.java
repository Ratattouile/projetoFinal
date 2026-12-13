package pt.ubi.di.pdm.projetofinal.alertas;

import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Date;

import pt.ubi.di.pdm.projetofinal.modelo.Produto;

/**
 * Regras que decidem quando um produto gera um alerta.
 * Usadas tanto pelo Worker (notificações) como pelo ecrã 8 (lista de alertas),
 * para os dois mostrarem sempre o mesmo resultado.
 *
 * A primeira parte não depende do Android nem do Firebase, por isso tem testes unitários.
 */
public final class RegrasAlerta {

    private RegrasAlerta() { }

    // ------------------------------------------------------------------
    // Regras puras (sem Android)
    // ------------------------------------------------------------------

    /** Número de dias entre hoje e a validade (negativo se o produto já expirou). */
    public static long diasAteValidade(LocalDate validade, LocalDate hoje) {
        return ChronoUnit.DAYS.between(hoje, validade);
    }

    /**
     * Há alerta quando "data de validade menos diasAviso" já chegou,
     * ou seja, quando faltam diasAviso dias ou menos (inclui os produtos já expirados).
     */
    public static boolean deveAlertar(LocalDate validade, int diasAviso, LocalDate hoje) {
        return diasAteValidade(validade, hoje) <= diasAviso;
    }

    /**
     * Tempo, em milissegundos, até à próxima ocorrência da hora escolhida.
     * Se a hora de hoje já passou, conta até à mesma hora de amanhã.
     */
    public static long atrasoAteProximaVerificacaoMs(ZonedDateTime agora, int hora, int minuto) {
        ZonedDateTime proxima = agora.withHour(hora).withMinute(minuto).withSecond(0).withNano(0);
        if (!proxima.isAfter(agora)) {
            proxima = proxima.plusDays(1);
        }
        return Duration.between(agora, proxima).toMillis();
    }

    // ------------------------------------------------------------------
    // Ligação à classe Produto do Elemento 1
    // ------------------------------------------------------------------

    /** Data de validade do produto, no fuso horário do telemóvel. */
    public static LocalDate validadeDe(Produto produto) {
        // ATENÇÃO: se o getDataValidade() do Elemento 1 devolver java.util.Date
        // em vez de Timestamp, apagar o ".toDate()".
        Date data = produto.getDataValidade().toDate();
        return data.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    /** Dias de aviso do produto. O duplo cast funciona quer o getter devolva int, long, Integer ou Long. */
    public static int diasAvisoDe(Produto produto) {
        return (int) (long) produto.getDiasAviso();
    }

    public static boolean estaAtivo(Produto produto) {
        return "ATIVO".equals(produto.getEstado());
    }

    public static long diasRestantes(Produto produto, LocalDate hoje) {
        return diasAteValidade(validadeDe(produto), hoje);
    }

    /** Um produto "perto do fim da validade" é o que já entrou no período de aviso. */
    public static boolean deveAlertar(Produto produto, LocalDate hoje) {
        return estaAtivo(produto) && deveAlertar(validadeDe(produto), diasAvisoDe(produto), hoje);
    }
}
