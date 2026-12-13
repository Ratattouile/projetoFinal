package pt.ubi.di.pdm.projetofinal;

import android.content.Context;
import android.content.SharedPreferences;

// Definições dos alertas (ecrã 8), guardadas em SharedPreferences
public final class Preferencias {

    private static final String FICHEIRO = "definicoes_alertas";
    private static final String ATIVOS = "alertas_ativos";
    private static final String DIAS = "dias_defeito";
    private static final String HORA = "hora";
    private static final String MINUTO = "minuto";

    private Preferencias() {
    }

    private static SharedPreferences prefs(Context c) {
        return c.getApplicationContext().getSharedPreferences(FICHEIRO, Context.MODE_PRIVATE);
    }

    public static boolean ativos(Context c) {
        return prefs(c).getBoolean(ATIVOS, true);
    }

    public static void setAtivos(Context c, boolean ativos) {
        prefs(c).edit().putBoolean(ATIVOS, ativos).apply();
    }

    public static int diasPadrao(Context c) {
        return prefs(c).getInt(DIAS, 2);
    }

    public static void setDiasPadrao(Context c, int dias) {
        prefs(c).edit().putInt(DIAS, dias).apply();
    }

    public static int hora(Context c) {
        return prefs(c).getInt(HORA, 9);
    }

    public static int minuto(Context c) {
        return prefs(c).getInt(MINUTO, 0);
    }

    public static void setHora(Context c, int hora, int minuto) {
        prefs(c).edit().putInt(HORA, hora).putInt(MINUTO, minuto).apply();
    }
}
