package pt.ubi.di.pdm.projetofinal;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Locale;

import pt.ubi.di.pdm.projetofinal.data.ProdutoRepository;
import pt.ubi.di.pdm.projetofinal.databinding.ActivityProdutoDetalheBinding;
import pt.ubi.di.pdm.projetofinal.model.Produto;

// Ecrã 5 — Detalhe do produto (Elemento 1): consumido, desperdiçado e apagar
public class ProdutoDetalheActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "id";

    private ActivityProdutoDetalheBinding b;
    private final ProdutoRepository repositorio = new ProdutoRepository();
    private String id;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityProdutoDetalheBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        id = getIntent().getStringExtra(EXTRA_ID);
        if (id == null) {
            finish();
            return;
        }

        b.btnVoltar.setOnClickListener(v -> finish());
        b.btnConsumido.setOnClickListener(v -> mudarEstado(Produto.ESTADO_CONSUMIDO));
        b.btnDesperdicado.setOnClickListener(v -> mudarEstado(Produto.ESTADO_DESPERDICADO));
        b.btnApagar.setOnClickListener(v -> apagar());
        BarraNavegacao.configurar(this);

        repositorio.obter(id, new ProdutoRepository.ObterCallback() {
            @Override
            public void onProduto(Produto p) {
                if (p == null) {
                    Toast.makeText(ProdutoDetalheActivity.this, "Produto não encontrado", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }
                mostrar(p);
            }

            @Override
            public void onErro(Exception erro) {
                Toast.makeText(ProdutoDetalheActivity.this,
                        "Erro ao carregar: " + erro.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void mostrar(Produto p) {
        String local = Produto.LOCAL_FRIGORIFICO.equals(p.local) ? "Frigorífico" : "Despensa";
        b.txtNome.setText(p.nome);
        b.txtDetalhe.setText(local + " · " + p.categoria);
        b.txtQuantidade.setText(p.quantidade + " un.");
        String data = p.dataValidade == null ? "—"
                : new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(p.dataValidade.toDate());
        b.txtValidade.setText(ProdutoAdapter.textoUrgencia(p.diasAte()) + " · val. " + data);
        b.txtCodigo.setText(p.codigoBarras == null ? "Sem código de barras" : "Código " + p.codigoBarras);
    }

    private void mudarEstado(String estado) {
        setBotoesAtivos(false);
        repositorio.atualizarEstado(id, estado, new ProdutoRepository.Callback() {
            @Override
            public void onSucesso() {
                Toast.makeText(ProdutoDetalheActivity.this, "Atualizado", Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onErro(Exception erro) {
                setBotoesAtivos(true);
                Toast.makeText(ProdutoDetalheActivity.this,
                        "Não foi possível atualizar: " + erro.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void apagar() {
        setBotoesAtivos(false);
        repositorio.apagar(id, new ProdutoRepository.Callback() {
            @Override
            public void onSucesso() {
                Toast.makeText(ProdutoDetalheActivity.this, "Produto apagado", Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onErro(Exception erro) {
                setBotoesAtivos(true);
                Toast.makeText(ProdutoDetalheActivity.this,
                        "Não foi possível apagar: " + erro.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setBotoesAtivos(boolean ativos) {
        b.btnConsumido.setEnabled(ativos);
        b.btnDesperdicado.setEnabled(ativos);
        b.btnApagar.setEnabled(ativos);
    }
}
