package pt.ubi.di.pdm.projetofinal;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import pt.ubi.di.pdm.projetofinal.data.ProdutoRepository;
import pt.ubi.di.pdm.projetofinal.databinding.ActivityProdutoDetalheBinding;
import pt.ubi.di.pdm.projetofinal.model.Produto;

// Ecrã 5 — Detalhe do produto (Elemento 1): aviso de validade, consumido, desperdiçado e apagar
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
        b.rowReceitas.setOnClickListener(v ->
                startActivity(new Intent(this, ReceitasActivity.class)));

        b.btnEditar.setOnClickListener(v -> {
            Intent i = new Intent(this, AdicionarProdutoActivity.class);
            i.putExtra(AdicionarProdutoActivity.EXTRA_ID, id);
            startActivity(i);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (id != null) carregar();
    }

    private void carregar() {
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
        b.txtCategoria.setText(p.categoria + " · " + local);
        b.txtNome.setText(p.nome);
        b.txtCodigo.setText(p.codigoBarras == null ? "Sem código de barras" : "Código " + p.codigoBarras);
        b.txtQuantidade.setText(p.quantidade + (p.quantidade == 1 ? " unidade" : " unidades"));
        b.txtAdicionado.setText(ProdutoAdapter.data(p.dataAdicionado, "dd/MM/yyyy", "—"));
        b.txtAlerta.setText(textoAlerta(p));
    }

    // Ex.: "Expira hoje · validade 26/11/2026 · alerta 2 dias antes"
    private static String textoAlerta(Produto p) {
        long dias = p.diasAte();
        String quando;
        if (dias < 0) quando = "Expirado";
        else if (dias == 0) quando = "Expira hoje";
        else if (dias == 1) quando = "Expira amanhã";
        else quando = "Expira em " + dias + " dias";
        String data = ProdutoAdapter.data(p.dataValidade, "dd/MM/yyyy", "sem data");
        return quando + " · validade " + data + " · alerta " + p.diasAviso + " dias antes";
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
