package pt.ubi.di.pdm.projetofinal;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.tabs.TabLayout;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.List;

import pt.ubi.di.pdm.projetofinal.data.ProdutoRepository;
import pt.ubi.di.pdm.projetofinal.databinding.ActivityInventarioBinding;
import pt.ubi.di.pdm.projetofinal.model.Produto;

// Ecrã 2 — Inventário (Elemento 1): separadores Frigorífico / Despensa, ordenado por validade
public class InventarioActivity extends AppCompatActivity {

    private ActivityInventarioBinding b;
    private final ProdutoRepository repositorio = new ProdutoRepository();
    private final ProdutoAdapter adapter = new ProdutoAdapter();
    private ListenerRegistration ouvir;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityInventarioBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        b.rvProdutos.setLayoutManager(new LinearLayoutManager(this));
        b.rvProdutos.setAdapter(adapter);

        b.tabLocal.addTab(b.tabLocal.newTab().setText("Frigorífico"));
        b.tabLocal.addTab(b.tabLocal.newTab().setText("Despensa"));
        b.tabLocal.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                carregar(tab.getPosition() == 0 ? Produto.LOCAL_FRIGORIFICO : Produto.LOCAL_DESPENSA);
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });

        adapter.setOnClick(produto -> {
            Intent i = new Intent(this, ProdutoDetalheActivity.class);
            i.putExtra(ProdutoDetalheActivity.EXTRA_ID, produto.id);
            startActivity(i);
        });

        b.btnVoltar.setOnClickListener(v -> finish());
        BarraNavegacao.configurar(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Volta a carregar o separador atual (ex.: depois de apagar um produto)
        carregar(b.tabLocal.getSelectedTabPosition() == 1 ? Produto.LOCAL_DESPENSA : Produto.LOCAL_FRIGORIFICO);
    }

    private void carregar(String local) {
        if (ouvir != null) ouvir.remove();
        ouvir = repositorio.listarPorLocal(local, new ProdutoRepository.Listener() {
            @Override
            public void onProdutos(List<Produto> produtos) {
                adapter.definir(produtos);
                b.txtVazio.setVisibility(produtos.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onErro(Exception erro) {
                Toast.makeText(InventarioActivity.this,
                        "Erro ao carregar: " + erro.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (ouvir != null) ouvir.remove();
    }
}
