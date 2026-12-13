package pt.ubi.di.pdm.projetofinal.alertas;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Definições do ecrã 8 (Alertas), guardadas em SharedPreferences:
 * alertas ligados/desligados, dias de aviso por defeito e hora da verificação diária.
 *
 * O Elemento 2 deve usar diasAvisoPorDefeito() como valor inicial do campo
 * "Avisar-me X dias antes" no formulário de novo produto (ecrã 4).
 */
public final class DefinicoesAlertas {

    public static final int DIAS_AVISO_PADRAO = 3;
    public static final int HORA_PADRAO = 9;
    public static final int MINUTO_PADRAO = 0;

    private static final String FICHEIRO = "definicoes_alertas";
    private static final String CHAVE_ATIVOS = "alertas_ativos";
    private static final String CHAVE_DIAS_AVISO = "dias_aviso_por_defeito";
    private static final String CHAVE_HORA = "hora_verificacao";
    private static final String CHAVE_MINUTO = "minuto_verificacao";

    private DefinicoesAlertas() { }

    private static SharedPreferences preferencias(Context contexto) {
        return contexto.getApplicationContext().getSharedPreferences(FICHEIRO, Context.MODE_PRIVATE);
    }

    public static boolean alertasAtivos(Context contexto) {
        return preferencias(contexto).getBoolean(CHAVE_ATIVOS, true);
    }

    public static void definirAlertasAtivos(Context contexto, boolean ativos) {
        preferencias(contexto).edit().putBoolean(CHAVE_ATIVOS, ativos).apply();
    }

    public static int diasAvisoPorDefeito(Context contexto) {
        return preferencias(contexto).getInt(CHAVE_DIAS_AVISO, DIAS_AVISO_PADRAO);
    }

    public static void definirDiasAvisoPorDefeito(Context contexto, int dias) {
        preferencias(contexto).edit().putInt(CHAVE_DIAS_AVISO, dias).apply();
    }

    public static int horaVerificacao(Context contexto) {
        return preferencias(contexto).getInt(CHAVE_HORA, HORA_PADRAO);
    }

    public static int minutoVerificacao(Context contexto) {
        return preferencias(contexto).getInt(CHAVE_MINUTO, MINUTO_PADRAO);
    }

    public static void definirHoraVerificacao(Context contexto, int hora, int minuto) {
        preferencias(contexto).edit()
                .putInt(CHAVE_HORA, hora)
                .putInt(CHAVE_MINUTO, minuto)
                .apply();
    }
}
