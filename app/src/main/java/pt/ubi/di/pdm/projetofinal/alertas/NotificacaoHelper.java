package pt.ubi.di.pdm.projetofinal.alertas;

import android.annotation.SuppressLint;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.app.TaskStackBuilder;

import pt.ubi.di.pdm.projetofinal.ProdutoDetalheActivity;
import pt.ubi.di.pdm.projetofinal.R;
import pt.ubi.di.pdm.projetofinal.model.Produto;

/**
 * Tudo o que tem a ver com notificações de validade: canal, permissão,
 * criação da notificação e textos do prazo ("Expira amanhã", ...).
 *
 * Nota: assume minSdk 26 (Android 8), como indicado no relatório.
 */
public final class NotificacaoHelper {

    public static final String ID_CANAL = "canal_validades";

    public static final String EXTRA_ID_PRODUTO = "idProduto";

    private NotificacaoHelper() { }

    public static void criarCanal(Context contexto) {
        NotificationChannel canal = new NotificationChannel(
                ID_CANAL,
                contexto.getString(R.string.alerta_canal_nome),
                NotificationManager.IMPORTANCE_DEFAULT);
        canal.setDescription(contexto.getString(R.string.alerta_canal_descricao));

        NotificationManager gestor = contexto.getSystemService(NotificationManager.class);
        if (gestor != null) {
            gestor.createNotificationChannel(canal);
        }
    }

    public static boolean notificacoesPermitidas(Context contexto) {
        return NotificationManagerCompat.from(contexto).areNotificationsEnabled();
    }

    public static Intent criarIntencaoDetalheProduto(Context contexto, String idProduto) {
        Intent intencao = new Intent(contexto, ProdutoDetalheActivity.class);
        intencao.putExtra(ProdutoDetalheActivity.EXTRA_ID, idProduto);
        return intencao;
    }

    @SuppressLint("MissingPermission")
    public static void mostrarAlerta(Context contexto, Produto produto, long diasRestantes) {
        if (!notificacoesPermitidas(contexto)) {
            return;
        }

        PendingIntent pendente = TaskStackBuilder.create(contexto)
                .addNextIntent(criarIntencaoDetalheProduto(contexto, produto.getId()))
                .getPendingIntent(produto.getId().hashCode(),
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        String texto = descreverPrazo(contexto, diasRestantes)
                + " · " + nomeLocal(contexto, produto.getLocal());

        NotificationCompat.Builder construtor = new NotificationCompat.Builder(contexto, ID_CANAL)
                .setSmallIcon(R.drawable.ic_notificacao)
                .setContentTitle(produto.getNome())
                .setContentText(texto)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendente)
                .setAutoCancel(true);

        NotificationManagerCompat.from(contexto).notify(produto.getId().hashCode(), construtor.build());
    }

    public static String descreverPrazo(Context contexto, long dias) {
        Resources recursos = contexto.getResources();
        if (dias < 0) {
            int atraso = (int) -dias;
            return recursos.getQuantityString(R.plurals.alerta_prazo_expirado, atraso, atraso);
        }
        if (dias == 0) {
            return recursos.getString(R.string.alerta_prazo_hoje);
        }
        if (dias == 1) {
            return recursos.getString(R.string.alerta_prazo_amanha);
        }
        return recursos.getString(R.string.alerta_prazo_em_dias, (int) dias);
    }

    public static String nomeLocal(Context contexto, String local) {
        if ("FRIGORIFICO".equals(local)) {
            return contexto.getString(R.string.alerta_local_frigorifico);
        }
        if ("DESPENSA".equals(local)) {
            return contexto.getString(R.string.alerta_local_despensa);
        }
        return local == null ? "" : local;
    }
}
