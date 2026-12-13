package pt.ubi.di.pdm.projetofinal;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.chip.Chip;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

import pt.ubi.di.pdm.projetofinal.data.ProdutoRepository;
import pt.ubi.di.pdm.projetofinal.databinding.ActivityInventarioBinding;
import pt.ubi.di.pdm.projetofinal.model.Produto;

// Ecrã 2 — Inventário (Elemento 1): separadores com contagem, filtro por categoria, lista por validade
public class InventarioActivity extends AppCompatActivity {

    private static final String TODAS = "Por validade";
    private static final String[] CATEGORIAS_FILTRO =
            {TODAS, "Laticínios", "Carne / Peixe", "Legumes e fruta", "Mercearia"};

    private ActivityInventarioBinding b;
    private final ProdutoRepository repositorio = new ProdutoRepository();
    private final ProdutoAdapter adapter = new ProdutoAdapter();
    private final List<Produto> frigorifico = new ArrayList<>();
    private final List<Produto> despensa = new ArrayList<>();
    private ListenerRegistration ouvirFrigorifico;
    private ListenerRegistration ouvirDespensa;
    private String categoriaFiltro = null;   // null = todas, já ordenadas por validade

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityInventarioBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        b.rvProdutos.setLayoutManager(new LinearLayoutManager(this));
        b.rvProdutos.setAdapter(adapter);

        b.tabLocal.addTab(b.tabLocal.newTab().setText("Frigorífico (0)"));
        b.tabLocal.addTab(b.tabLocal.newTab().setText("Despensa (0)"));
        b.tabLocal.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                atualizarLista();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });

        criarFiltros();

        adapter.setOnClick(produto -> {
            Intent i = new Intent(this, ProdutoDetalheActivity.class);
            i.putExtra(ProdutoDetalheActivity.EXTRA_ID, produto.id);
            startActivity(i);
        });

        b.btnVoltar.setOnClickListener(v -> finish());
        b.btnAdicionar.setOnClickListener(v ->
                startActivity(new Intent(this, AdicionarProdutoActivity.class)));

        // Os dois locais ficam sempre a ouvir, para a contagem dos separadores estar certa
        ouvirFrigorifico = repositorio.listarPorLocal(Produto.LOCAL_FRIGORIFICO,
                new ProdutoRepository.Listener() {
                    @Override
                    public void onProdutos(List<Produto> produtos) {
                        frigorifico.clear();
                        frigorifico.addAll(produtos);
                        atualizarLista();
                    }

                    @Override
                    public void onErro(Exception erro) {
                        Toast.makeText(InventarioActivity.this,
                                "Erro ao carregar: " + erro.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });

        ouvirDespensa = repositorio.listarPorLocal(Produto.LOCAL_DESPENSA,
                new ProdutoRepository.Listener() {
                    @Override
                    public void onProdutos(List<Produto> produtos) {
                        despensa.clear();
                        despensa.addAll(produtos);
                        atualizarLista();
                    }

                    @Override
                    public void onErro(Exception erro) {
                        Toast.makeText(InventarioActivity.this,
                                "Erro ao carregar: " + erro.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });

        BarraNavegacao.configurar(this);
    }

    private void criarFiltros() {
        for (int i = 0; i < CATEGORIAS_FILTRO.length; i++) {
            String nome = CATEGORIAS_FILTRO[i];
            Chip chip = new Chip(this);
            chip.setText(nome);
            chip.setTextColor(getColorStateList(R.color.chip_texto));
            chip.setCheckable(true);
            chip.setChecked(i == 0);
            chip.setOnClickListener(v -> {
                categoriaFiltro = TODAS.equals(nome) ? null : nome;
                atualizarLista();
            });
            b.chipsCategoria.addView(chip);
        }
    }

    // Atualiza as contagens dos separadores e a lista do separador ativo
    private void atualizarLista() {
        if (b == null) return;
        if (b.tabLocal.getTabCount() == 2) {
            b.tabLocal.getTabAt(0).setText("Frigorífico (" + frigorifico.size() + ")");
            b.tabLocal.getTabAt(1).setText("Despensa (" + despensa.size() + ")");
        }

        List<Produto> base = b.tabLocal.getSelectedTabPosition() == 1 ? despensa : frigorifico;
        List<Produto> lista = new ArrayList<>();
        for (Produto p : base) {
            if (categoriaFiltro == null || categoriaFiltro.equals(p.categoria)) lista.add(p);
        }

        adapter.definir(lista);
        b.txtVazio.setVisibility(lista.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (ouvirFrigorifico != null) ouvirFrigorifico.remove();
        if (ouvirDespensa != null) ouvirDespensa.remove();
    }
}
