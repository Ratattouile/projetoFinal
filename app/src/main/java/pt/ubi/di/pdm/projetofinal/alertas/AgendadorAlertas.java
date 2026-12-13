package pt.ubi.di.pdm.projetofinal.alertas;

import android.content.Context;

import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.time.ZonedDateTime;
import java.util.concurrent.TimeUnit;

/**
 * Agenda no WorkManager a verificação diária das validades.
 *
 * A verificação é um PeriodicWorkRequest de 24 em 24 horas. O atraso inicial é calculado para
 * a primeira execução calhar na hora escolhida no ecrã 8. O Android não garante a hora exata:
 * pode atrasar alguns minutos (poupança de bateria, modo Doze).
 */
public final class AgendadorAlertas {

    public static final String NOME_TRABALHO_DIARIO = "verificacao_diaria_validades";

    private AgendadorAlertas() { }

    /** Chamado no arranque da app: só cria o agendamento se ainda não existir. */
    public static void garantirAgendamento(Context contexto) {
        agendar(contexto);
    }

    /**
     * Chamado quando as definições mudam (alertas ligados/desligados ou nova hora).
     * Cancela o agendamento anterior, para que a nova hora comece a contar logo.
     */
    public static void reagendar(Context contexto) {
        WorkManager.getInstance(contexto).cancelUniqueWork(NOME_TRABALHO_DIARIO);
        agendar(contexto);
    }

    private static void agendar(Context contexto) {
        WorkManager gestor = WorkManager.getInstance(contexto);

        if (!DefinicoesAlertas.alertasAtivos(contexto)) {
            gestor.cancelUniqueWork(NOME_TRABALHO_DIARIO);
            return;
        }

        long atrasoInicialMs = RegrasAlerta.atrasoAteProximaVerificacaoMs(
                ZonedDateTime.now(),
                DefinicoesAlertas.horaVerificacao(contexto),
                DefinicoesAlertas.minutoVerificacao(contexto));

        PeriodicWorkRequest pedido = new PeriodicWorkRequest.Builder(
                VerificadorValidadeWorker.class, 24, TimeUnit.HOURS)
                .setInitialDelay(atrasoInicialMs, TimeUnit.MILLISECONDS)
                .build();

        // KEEP: se já existir um agendamento com este nome, não faz nada
        gestor.enqueueUniquePeriodicWork(NOME_TRABALHO_DIARIO, ExistingPeriodicWorkPolicy.KEEP, pedido);
    }

    /** Pede uma verificação imediata, útil para testar sem esperar 24 horas. */
    public static void verificarAgora(Context contexto) {
        OneTimeWorkRequest pedido = new OneTimeWorkRequest.Builder(VerificadorValidadeWorker.class).build();
        WorkManager.getInstance(contexto).enqueue(pedido);
    }
}
