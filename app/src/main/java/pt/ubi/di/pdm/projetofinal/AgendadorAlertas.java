package pt.ubi.di.pdm.projetofinal;

import android.content.Context;

import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.util.Calendar;
import java.util.concurrent.TimeUnit;

// Agenda a verificação diária das validades (WorkManager, a cada 24 h, à hora escolhida)
public final class AgendadorAlertas {

    public static final String NOME_TRABALHO = "verificar_validades";

    private AgendadorAlertas() {
    }

    public static void agendar(Context c) {
        WorkManager wm = WorkManager.getInstance(c);
        if (!Preferencias.ativos(c)) {
            wm.cancelUniqueWork(NOME_TRABALHO);
            return;
        }

        Calendar agora = Calendar.getInstance();
        Calendar proxima = Calendar.getInstance();
        proxima.set(Calendar.HOUR_OF_DAY, Preferencias.hora(c));
        proxima.set(Calendar.MINUTE, Preferencias.minuto(c));
        proxima.set(Calendar.SECOND, 0);
        proxima.set(Calendar.MILLISECOND, 0);
        if (!proxima.after(agora)) proxima.add(Calendar.DAY_OF_YEAR, 1);
        long atraso = proxima.getTimeInMillis() - agora.getTimeInMillis();

        PeriodicWorkRequest pedido =
                new PeriodicWorkRequest.Builder(VerificarValidadesWorker.class, 24, TimeUnit.HOURS)
                        .setInitialDelay(atraso, TimeUnit.MILLISECONDS)
                        .build();
        wm.enqueueUniquePeriodicWork(NOME_TRABALHO, ExistingPeriodicWorkPolicy.UPDATE, pedido);
    }
}
