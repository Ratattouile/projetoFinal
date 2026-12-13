package pt.ubi.di.pdm.projetofinal.alertas;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.google.android.gms.tasks.Tasks;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import pt.ubi.di.pdm.projetofinal.integracao.FonteProdutos;
import pt.ubi.di.pdm.projetofinal.modelo.Produto;

/**
 * Trabalho em segundo plano que corre todos os dias (agendado pelo AgendadorAlertas).
 * Lê os produtos ativos e lança uma notificação por cada produto cuja data de validade
 * menos diasAviso já chegou. Funciona com a app fechada e sem internet
 * (o Firestore usa a cache local).
 */
public class VerificadorValidadeWorker extends Worker {

    private static final String ETIQUETA = "VerificadorValidade";
    private static final int MAXIMO_TENTATIVAS = 3;

    public VerificadorValidadeWorker(@NonNull Context contexto, @NonNull WorkerParameters parametros) {
        super(contexto, parametros);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context contexto = getApplicationContext();

        if (!DefinicoesAlertas.alertasAtivos(contexto)) {
            return Result.success();
        }
        NotificacaoHelper.criarCanal(contexto);

        try {
            // O doWork() já corre numa thread de fundo, por isso podemos esperar pelo resultado
            List<Produto> produtos = Tasks.await(
                    FonteProdutos.obter().listarAtivos(), 30, TimeUnit.SECONDS);

            LocalDate hoje = LocalDate.now();
            int enviados = 0;
            for (Produto produto : produtos) {
                if (RegrasAlerta.deveAlertar(produto, hoje)) {
                    long dias = RegrasAlerta.diasRestantes(produto, hoje);
                    NotificacaoHelper.mostrarAlerta(contexto, produto, dias);
                    enviados++;
                }
            }
            Log.d(ETIQUETA, "Verificação concluída: " + enviados + " alerta(s) enviado(s).");
            return Result.success();

        } catch (ExecutionException | TimeoutException erro) {
            Log.w(ETIQUETA, "Não foi possível ler os produtos.", erro);
            if (getRunAttemptCount() < MAXIMO_TENTATIVAS) {
                return Result.retry();
            }
            // Desiste desta execução; a verificação do dia seguinte tenta outra vez
            return Result.success();

        } catch (InterruptedException erro) {
            Thread.currentThread().interrupt();
            return Result.retry();
        }
    }
}
