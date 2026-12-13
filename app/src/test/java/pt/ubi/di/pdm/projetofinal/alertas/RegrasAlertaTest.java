package pt.ubi.di.pdm.projetofinal.alertas;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/** Testes unitários das regras de alerta. Correm no computador, sem telemóvel nem emulador. */
public class RegrasAlertaTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 12, 5);

    @Test
    public void alertaQuandoFaltamExatamenteOsDiasDeAviso() {
        assertTrue(RegrasAlerta.deveAlertar(HOJE.plusDays(3), 3, HOJE));
    }

    @Test
    public void semAlertaQuandoFaltamMaisDiasDoQueOAviso() {
        assertFalse(RegrasAlerta.deveAlertar(HOJE.plusDays(4), 3, HOJE));
    }

    @Test
    public void alertaNoDiaDaValidade() {
        assertTrue(RegrasAlerta.deveAlertar(HOJE, 0, HOJE));
    }

    @Test
    public void alertaQuandoOProdutoJaExpirou() {
        assertTrue(RegrasAlerta.deveAlertar(HOJE.minusDays(2), 3, HOJE));
    }

    @Test
    public void diasAteValidadeSaoNegativosQuandoJaExpirou() {
        assertEquals(-2, RegrasAlerta.diasAteValidade(HOJE.minusDays(2), HOJE));
        assertEquals(0, RegrasAlerta.diasAteValidade(HOJE, HOJE));
        assertEquals(10, RegrasAlerta.diasAteValidade(HOJE.plusDays(10), HOJE));
    }

    @Test
    public void atrasoAteAHoraDeHojeQuandoAindaNaoPassou() {
        ZonedDateTime agora = ZonedDateTime.of(2026, 12, 5, 8, 0, 0, 0, ZoneId.of("Europe/Lisbon"));
        // das 08:00 às 09:00 é uma hora
        assertEquals(60L * 60L * 1000L, RegrasAlerta.atrasoAteProximaVerificacaoMs(agora, 9, 0));
    }

    @Test
    public void atrasoAteAHoraDeAmanhaQuandoJaPassou() {
        ZonedDateTime agora = ZonedDateTime.of(2026, 12, 5, 10, 0, 0, 0, ZoneId.of("Europe/Lisbon"));
        // das 10:00 de hoje às 09:00 de amanhã são 23 horas
        assertEquals(23L * 60L * 60L * 1000L, RegrasAlerta.atrasoAteProximaVerificacaoMs(agora, 9, 0));
    }
}
