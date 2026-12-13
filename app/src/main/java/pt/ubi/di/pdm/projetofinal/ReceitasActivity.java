package pt.ubi.di.pdm.projetofinal;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import pt.ubi.di.pdm.projetofinal.data.ProdutoRepository;
import pt.ubi.di.pdm.projetofinal.databinding.ActivityReceitasBinding;
import pt.ubi.di.pdm.projetofinal.model.Produto;
import pt.ubi.di.pdm.projetofinal.model.Receita;

// Ecrã 6 — Receitas sugeridas (Elemento 3): ordenadas pelas que usam produtos a expirar primeiro
public class ReceitasActivity extends AppCompatActivity {

    private static final int MAX_INGREDIENTES_PESQUISADOS = 5;

    private ActivityReceitasBinding b;
    private final ProdutoRepository repositorio = new ProdutoRepository();
    private final ReceitaAdapter adapter = new ReceitaAdapter();
    private final ExecutorService rede = Executors.newSingleThreadExecutor();
    private final Handler principal = new Handler(Looper.getMainLooper());
    private TheMealDbApi api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityReceitasBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        api = TheMealDbApi.criar();
        b.rvReceitas.setLayoutManager(new LinearLayoutManager(this));
        b.rvReceitas.setAdapter(adapter);
        adapter.setOnClick(receita -> {
            Intent i = new Intent(this, ReceitaDetalheActivity.class);
            i.putExtra(ReceitaDetalheActivity.EXTRA_ID, receita.id);
            i.putExtra(ReceitaDetalheActivity.EXTRA_NOME, receita.nome);
            startActivity(i);
        });

        b.btnAtualizar.setOnClickListener(v -> carregar());
        BarraNavegacao.configurar(this);
        carregar();
    }

    private void carregar() {
        mostrarEstado("A procurar receitas com o que tem em casa…", true);
        repositorio.listarAtivos(new ProdutoRepository.ListaCallback() {
            @Override
            public void onLista(List<Produto> produtos) {
                List<Produto> ordenados = new ArrayList<>(produtos);
                Collections.sort(ordenados, (x, y) -> Long.compare(x.diasAte(), y.diasAte()));
                rede.execute(() -> pesquisar(ordenados));
            }

            @Override
            public void onErro(Exception erro) {
                mostrarEstado("Sem ligação ao inventário: " + erro.getMessage(), false);
            }
        });
    }

    // Corre em background: uma chamada por ingrediente, depois junta e ordena
    private void pesquisar(List<Produto> produtos) {
        Map<String, Receita> porId = new LinkedHashMap<>();
        Map<String, Integer> pesquisados = new LinkedHashMap<>();
        try {
            for (Produto p : produtos) {
                String en = Ingredientes.traduzir(p.nome);
                if (en == null || pesquisados.containsKey(en)) continue;
                if (pesquisados.size() >= MAX_INGREDIENTES_PESQUISADOS) break;
                pesquisados.put(en, 1);

                JsonObject resposta = api.filtrarPorIngrediente(en).execute().body();
                if (resposta == null || !resposta.has("meals") || resposta.get("meals").isJsonNull()) continue;
                for (JsonElement e : resposta.getAsJsonArray("meals")) {
                    JsonObject m = e.getAsJsonObject();
                    String id = m.get("idMeal").getAsString();
                    Receita r = porId.get(id);
                    if (r == null) {
                        r = new Receita(id, m.get("strMeal").getAsString(), m.get("strMealThumb").getAsString());
                        porId.put(id, r);
                    }
                    for (Produto q : produtos) {
                        if (Ingredientes.corresponde(q, en) && !r.produtosUsados.contains(q.nome)) {
                            r.produtosUsados.add(q.nome);
                            r.diasMinimos = Math.min(r.diasMinimos, q.diasAte());
                        }
                    }
                }
            }
        } catch (Exception erro) {
            principal.post(() -> mostrarEstado("Não foi possível obter receitas. Verifique a ligação.", false));
            return;
        }

        List<Receita> lista = new ArrayList<>(porId.values());
        // Primeiro as que usam mais produtos, depois as que usam o produto que expira mais cedo
        Collections.sort(lista, (x, y) -> {
            int porQuantidade = Integer.compare(y.produtosUsados.size(), x.produtosUsados.size());
            return porQuantidade != 0 ? porQuantidade : Long.compare(x.diasMinimos, y.diasMinimos);
        });

        principal.post(() -> {
            adapter.definir(lista);
            if (lista.isEmpty()) {
                mostrarEstado("Sem sugestões. Os nomes dos produtos ainda não batem com as receitas "
                        + "(a lista de traduções é pequena).", false);
            } else {
                b.txtEstado.setVisibility(View.GONE);
            }
            b.progresso.setVisibility(View.GONE);
        });
    }

    private void mostrarEstado(String texto, boolean aCarregar) {
        b.txtEstado.setText(texto);
        b.txtEstado.setVisibility(View.VISIBLE);
        b.progresso.setVisibility(aCarregar ? View.VISIBLE : View.GONE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        rede.shutdownNow();
    }
}
