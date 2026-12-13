package pt.ubi.di.pdm.projetofinal;

import android.app.Application;

import pt.ubi.di.pdm.projetofinal.alertas.AgendadorAlertas;
import pt.ubi.di.pdm.projetofinal.alertas.NotificacaoHelper;

/**
 * Classe Application da aplicação (parte do Elemento 3).
 * O onCreate() corre uma única vez, quando o processo da aplicação arranca.
 *
 * Se o Elemento 1 já tiver uma classe Application, basta copiar as duas
 * linhas do onCreate() para essa classe e apagar este ficheiro.
 */
public class AntiDesperdicioApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        // O canal de notificações é obrigatório a partir do Android 8
        NotificacaoHelper.criarCanal(this);

        // Garante que a verificação diária das validades está agendada.
        // Se o agendamento já existir, não é alterado.
        AgendadorAlertas.garantirAgendamento(this);
    }
}
