package pt.ubi.di.pdm.projetofinal;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import pt.ubi.di.pdm.projetofinal.data.ProdutoRepository;
import pt.ubi.di.pdm.projetofinal.databinding.ActivityReceitaDetalheBinding;
import pt.ubi.di.pdm.projetofinal.model.Produto;

// Ecrã 7 — Detalhe da receita (Elemento 3): ingredientes (com o que existe em casa), passos e "Cozinhei"
public class ReceitaDetalheActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "id";
    public static final String EXTRA_NOME = "nome";

    private ActivityReceitaDetalheBinding b;
    private final ProdutoRepository repositorio = new ProdutoRepository();
    private final ExecutorService rede = Executors.newSingleThreadExecutor();
    private final Handler principal = new Handler(Looper.getMainLooper());
    private TheMealDbApi api;
    private String idReceita;
    private final List<Produto> noInventario = new ArrayList<>();
    private final List<Produto> aUsar = new ArrayList<>();   // produtos do inventário que a receita usa

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityReceitaDetalheBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        idReceita = getIntent().getStringExtra(EXTRA_ID);
        if (idReceita == null) {
            finish();
            return;
        }
        String nome = getIntent().getStringExtra(EXTRA_NOME);
        b.txtNome.setText(nome == null ? "Receita" : nome);
        api = TheMealDbApi.criar();

        b.btnVoltar.setOnClickListener(v -> finish());
        b.btnCozinhei.setOnClickListener(v -> cozinhei());

        repositorio.listarAtivos(new ProdutoRepository.ListaCallback() {
            @Override
            public void onLista(List<Produto> produtos) {
                noInventario.clear();
                noInventario.addAll(produtos);
                rede.execute(ReceitaDetalheActivity.this::carregarReceita);
            }

            @Override
            public void onErro(Exception erro) {
                mostrarErro("Não foi possível ler o inventário: " + erro.getMessage());
            }
        });
    }

    // Corre em background: vai buscar a receita à TheMealDB
    private void carregarReceita() {
        try {
            JsonObject resposta = api.detalhe(idReceita).execute().body();
            if (resposta == null || !resposta.has("meals") || resposta.get("meals").isJsonNull()) {
                principal.post(() -> mostrarErro("Receita não encontrada."));
                return;
            }
            JsonObject m = resposta.getAsJsonArray("meals").get(0).getAsJsonObject();

            List<String[]> ingredientes = new ArrayList<>();   // {ingrediente, medida}
            for (int i = 1; i <= 20; i++) {
                String ing = texto(m, "strIngredient" + i);
                if (ing == null || ing.trim().isEmpty()) continue;
                String med = texto(m, "strMeasure" + i);
                ingredientes.add(new String[]{ing.trim(), med == null ? "" : med.trim()});
            }
            String instrucoes = texto(m, "strInstructions");
            String categoria = texto(m, "strCategory");
            String area = texto(m, "strArea");

            principal.post(() -> mostrar(ingredientes, instrucoes, categoria, area));
        } catch (Exception erro) {
            principal.post(() -> mostrarErro("Sem ligação à receita. Tente de novo."));
        }
    }

    private static String texto(JsonObject o, String chave) {
        JsonElement e = o.get(chave);
        return (e == null || e.isJsonNull()) ? null : e.getAsString();
    }

    private void mostrar(List<String[]> ingredientes, String instrucoes, String categoria, String area) {
        b.txtMeta.setText((categoria == null ? "" : categoria) + (area == null ? "" : " · " + area));
        b.layoutIngredientes.removeAllViews();
        aUsar.clear();

        for (String[] ing : ingredientes) {
            Produto correspondente = null;
            for (Produto p : noInventario) {
                if (!aUsar.contains(p) && Ingredientes.corresponde(p, ing[0])) {
                    correspondente = p;
                    break;
                }
            }

            String local = "";
            if (correspondente != null) {
                local = " · " + (Produto.LOCAL_FRIGORIFICO.equals(correspondente.local) ? "Frigorífico" : "Despensa")
                        + " · " + ProdutoAdapter.textoUrgencia(correspondente.diasAte());
            }
            String medida = ing[1].isEmpty() ? "" : " — " + ing[1];

            TextView linha = new TextView(this);
            linha.setText((correspondente == null ? "○  " : "✓  ") + ing[0] + medida + local);
            linha.setTextSize(15);
            linha.setPadding(0, 10, 0, 10);
            b.layoutIngredientes.addView(linha);

            if (correspondente != null) aUsar.add(correspondente);
        }

        b.txtPassos.setText(instrucoes == null ? "Sem passos." : instrucoes.trim());
        b.progresso.setVisibility(View.GONE);
    }

    // Marca como consumidos os produtos que a receita usa
    private void cozinhei() {
        if (aUsar.isEmpty()) {
            Toast.makeText(this, "Nenhum ingrediente desta receita está no inventário.", Toast.LENGTH_LONG).show();
            return;
        }
        b.btnCozinhei.setEnabled(false);
        final int total = aUsar.size();
        AtomicInteger feitos = new AtomicInteger();
        AtomicInteger falhas = new AtomicInteger();

        for (Produto p : aUsar) {
            repositorio.atualizarEstado(p.id, Produto.ESTADO_CONSUMIDO, new ProdutoRepository.Callback() {
                @Override
                public void onSucesso() {
                    feitos.incrementAndGet();
                    terminar(total, feitos, falhas);
                }

                @Override
                public void onErro(Exception erro) {
                    falhas.incrementAndGet();
                    terminar(total, feitos, falhas);
                }
            });
        }
    }

    private void terminar(int total, AtomicInteger feitos, AtomicInteger falhas) {
        if (feitos.get() + falhas.get() < total) return;
        Toast.makeText(this, feitos.get() + " produto(s) marcados como consumidos"
                + (falhas.get() > 0 ? ", " + falhas.get() + " com erro" : ""), Toast.LENGTH_LONG).show();
        finish();
    }

    private void mostrarErro(String texto) {
        b.progresso.setVisibility(View.GONE);
        Toast.makeText(this, texto, Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        rede.shutdownNow();
    }
}
