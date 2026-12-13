package pt.ubi.di.pdm.projetofinal;

import android.annotation.SuppressLint;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import pt.ubi.di.pdm.projetofinal.model.Produto;

// Canal e notificações locais de validade (sem FCM, funciona sem internet)
public final class Notificacoes {

    public static final String CANAL = "validades";

    private Notificacoes() {
    }

    public static void criarCanal(Context c) {
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.O) return;
        NotificationChannel canal = new NotificationChannel(CANAL, "Validades",
                android.app.NotificationManager.IMPORTANCE_DEFAULT);
        canal.setDescription("Avisos de produtos perto do fim da validade");
        c.getSystemService(NotificationManager.class).createNotificationChannel(canal);
    }

    @SuppressLint("MissingPermission")   // a permissão é verificada com areNotificationsEnabled()
    public static void mostrar(Context c, Produto p) {
        NotificationManagerCompat gestor = NotificationManagerCompat.from(c);
        if (!gestor.areNotificationsEnabled() || p.id == null) return;

        Intent abrir = new Intent(c, ProdutoDetalheActivity.class);
        abrir.putExtra(ProdutoDetalheActivity.EXTRA_ID, p.id);
        abrir.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        PendingIntent ao_tocar = PendingIntent.getActivity(c, p.id.hashCode(), abrir,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        long dias = p.diasAte();
        String quando = dias < 0 ? "já expirou" : dias == 0 ? "expira hoje"
                : dias == 1 ? "expira amanhã" : "expira em " + dias + " dias";

        NotificationCompat.Builder notificacao = new NotificationCompat.Builder(c, CANAL)
                .setSmallIcon(R.drawable.ic_notifications_outline)
                .setContentTitle("O " + p.nome + " " + quando)
                .setContentText("Toque para ver o produto e marcar como usado.")
                .setAutoCancel(true)
                .setContentIntent(ao_tocar);

        gestor.notify(p.id.hashCode(), notificacao.build());
    }
}
