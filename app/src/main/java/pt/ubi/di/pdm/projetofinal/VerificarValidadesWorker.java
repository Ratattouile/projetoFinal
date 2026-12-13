package pt.ubi.di.pdm.projetofinal;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.google.firebase.auth.FirebaseAuth;

import java.util.List;

import pt.ubi.di.pdm.projetofinal.data.ProdutoRepository;
import pt.ubi.di.pdm.projetofinal.model.Produto;

// Corre em background, uma vez por dia, mesmo com a app fechada.
// Para cada produto cuja validade já está dentro do aviso, lança uma notificação.
public class VerificarValidadesWorker extends Worker {

    public VerificarValidadesWorker(@NonNull Context contexto, @NonNull WorkerParameters parametros) {
        super(contexto, parametros);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context c = getApplicationContext();
        if (!Preferencias.ativos(c)) return Result.success();
        if (FirebaseAuth.getInstance().getCurrentUser() == null) return Result.success();

        try {
            List<Produto> produtos = new ProdutoRepository().listarAtivosSincrono();
            Notificacoes.criarCanal(c);
            for (Produto p : produtos) {
                if (p.aExpirar()) Notificacoes.mostrar(c, p);
            }
            return Result.success();
        } catch (Exception erro) {
            return Result.retry();
        }
    }
}
