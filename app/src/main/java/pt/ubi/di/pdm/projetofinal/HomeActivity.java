package pt.ubi.di.pdm.projetofinal;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import pt.ubi.di.pdm.projetofinal.data.ProdutoRepository;
import pt.ubi.di.pdm.projetofinal.model.Produto;
import pt.ubi.di.pdm.projetofinal.receitas.Receita;
import pt.ubi.di.pdm.projetofinal.receitas.ReceitaRepository;
import pt.ubi.di.pdm.projetofinal.receitas.Retorno;

// Ecrã 1 — Início (Elemento 1)
public class HomeActivity extends AppCompatActivity {

    private static final int MAX_A_EXPIRAR = 3;

    private final ProdutoRepository repositorio = new ProdutoRepository();
    private final ProdutoAdapter adapterExpira = new ProdutoAdapter();
    private final List<Produto> frigorifico = new ArrayList<>();
    private final List<Produto> despensa = new ArrayList<>();
    private ListenerRegistration ouvirFrigorifico;
    private ListenerRegistration ouvirDespensa;

    private TextView tvFrigorifico;
    private TextView tvDespensa;
    private TextView txtExpiringVazio;
    private TextView tvBadge;
    private ReceitaRepository repositorioReceitas;
    private String chaveReceitaAtual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        TextView tvUser = findViewById(R.id.tvUserName);
        // Terminar sessão: toca no nome para sair da conta
        tvUser.setOnClickListener(v -> new MaterialAlertDialogBuilder(this)
                .setTitle("Terminar sessão")
                .setMessage("Queres sair da conta?")
                .setPositiveButton("Sair", (dialogo, escolha) -> {
                    FirebaseAuth.getInstance().signOut();
                    Intent i = new Intent(this, LoginActivity.class);
                    i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(i);
                })
                .setNegativeButton("Cancelar", null)
                .show());
        if (user != null) {
            String nome = user.getDisplayName();
            if (nome == null || nome.isEmpty()) {
                nome = user.getEmail() != null ? user.getEmail().split("@")[0] : "Utilizador";
            }
            tvUser.setText(nome);
        }

        // Pesquisa: por agora abre o Inventário (a pesquisa por texto fica para depois)
        View.OnClickListener abrirInventario = v ->
                startActivity(new Intent(this, InventarioActivity.class));
        findViewById(R.id.cardSearch).setOnClickListener(abrirInventario);
        EditText etSearch = findViewById(R.id.etSearch);
        etSearch.setFocusable(false);
        etSearch.setOnClickListener(abrirInventario);

        tvBadge = findViewById(R.id.tvNotificationBadge);

        // Sino: abre os Alertas, como na wireframe
        View.OnClickListener abrirAlertas = v ->
                startActivity(new Intent(this, AlertasActivity.class));
        findViewById(R.id.btnNotificationsContainer).setOnClickListener(abrirAlertas);
        findViewById(R.id.btnNotifications).setOnClickListener(abrirAlertas);

        repositorioReceitas = new ReceitaRepository(this);

        tvFrigorifico = findViewById(R.id.tvFridgeSummary);
        tvDespensa = findViewById(R.id.tvPantrySummary);
        txtExpiringVazio = findViewById(R.id.txtExpiringVazio);

        RecyclerView rv = findViewById(R.id.rvExpiring);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapterExpira);
        adapterExpira.setOnClick(produto -> {
            Intent i = new Intent(this, ProdutoDetalheActivity.class);
            i.putExtra(ProdutoDetalheActivity.EXTRA_ID, produto.id);
            startActivity(i);
        });

        findViewById(R.id.tvSeeAll).setOnClickListener(v ->
                startActivity(new Intent(this, InventarioActivity.class)));

        ouvirFrigorifico = repositorio.listarPorLocal(Produto.LOCAL_FRIGORIFICO,
                new ProdutoRepository.Listener() {
                    @Override
                    public void onProdutos(List<Produto> produtos) {
                        frigorifico.clear();
                        frigorifico.addAll(produtos);
                        atualizarEcra();
                    }

                    @Override
                    public void onErro(Exception erro) {
                        tvFrigorifico.setText("Não foi possível carregar");
                    }
                });

        ouvirDespensa = repositorio.listarPorLocal(Produto.LOCAL_DESPENSA,
                new ProdutoRepository.Listener() {
                    @Override
                    public void onProdutos(List<Produto> produtos) {
                        despensa.clear();
                        despensa.addAll(produtos);
                        atualizarEcra();
                    }

                    @Override
                    public void onErro(Exception erro) {
                        tvDespensa.setText("Não foi possível carregar");
                    }
                });

        findViewById(R.id.cardSuggestedRecipe).setOnClickListener(v ->
                startActivity(new Intent(this, ReceitasActivity.class)));

        // Verificação diária das validades (notificações mesmo com a app fechada)

        BarraNavegacao.configurar(this);
    }

    // Recalcula contagens e a lista "A expirar em breve" com os dois locais
    private void atualizarEcra() {
        tvFrigorifico.setText(resumo(frigorifico));
        tvDespensa.setText(resumo(despensa));

        List<Produto> todos = new ArrayList<>(frigorifico);
        todos.addAll(despensa);
        List<Produto> aExpirar = new ArrayList<>();
        for (Produto p : todos) {
            if (p.aExpirar()) aExpirar.add(p);
        }
        Collections.sort(aExpirar, Comparator.comparingLong(Produto::diasAte));
        List<Produto> top = aExpirar.subList(0, Math.min(MAX_A_EXPIRAR, aExpirar.size()));

        adapterExpira.definir(new ArrayList<>(top));
        txtExpiringVazio.setVisibility(top.isEmpty() ? View.VISIBLE : View.GONE);

        carregarReceitaSugerida(todos, aExpirar);

        // Badge de notificações: número de produtos a expirar
        if (aExpirar.isEmpty()) {
            tvBadge.setVisibility(View.GONE);
        } else {
            tvBadge.setText(String.valueOf(aExpirar.size()));
            tvBadge.setVisibility(View.VISIBLE);
        }
    }

    // Receita sugerida: a que usa mais produtos a expirar. Só volta a pesquisar
    // quando a lista de produtos a expirar muda, para poupar pedidos à API.
    private void carregarReceitaSugerida(List<Produto> todos, List<Produto> aExpirar) {
        View cartao = findViewById(R.id.cardSuggestedRecipe);
        List<String> ids = new ArrayList<>();
        for (Produto p : aExpirar) ids.add(p.id);
        Collections.sort(ids);
        String chave = String.join(",", ids);
        if (chave.equals(chaveReceitaAtual)) return;
        chaveReceitaAtual = chave;
        if (aExpirar.isEmpty()) {
            cartao.setVisibility(View.GONE);
            return;
        }
        repositorioReceitas.obterReceitaSugerida(todos, new Retorno<Receita>() {
            @Override
            public void aoSucesso(Receita receita) {
                if (receita == null) {
                    cartao.setVisibility(View.GONE);
                    return;
                }
                cartao.setVisibility(View.VISIBLE);
                ((TextView) findViewById(R.id.tvRecipeTitle)).setText(receita.getTitulo());
                ((TextView) findViewById(R.id.tvRecipeMeta)).setText(
                        "Usa " + receita.getProdutosAExpirar() + " produtos a expirar · "
                        + receita.getTempoPreparacaoMin() + " min");
                Glide.with(HomeActivity.this).load(receita.getImagemUrl()).centerCrop()
                        .into((ImageView) findViewById(R.id.ivRecipeThumb));
            }

            @Override
            public void aoErro(String mensagem) {
                cartao.setVisibility(View.GONE);
            }
        });
    }

    private static String resumo(List<Produto> produtos) {
        int aExpirar = 0;
        for (Produto p : produtos) {
            if (p.aExpirar()) aExpirar++;
        }
        return produtos.size() + " produtos · " + aExpirar + " a expirar";
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (ouvirFrigorifico != null) ouvirFrigorifico.remove();
        if (ouvirDespensa != null) ouvirDespensa.remove();
    }
}
