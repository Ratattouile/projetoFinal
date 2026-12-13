package pt.ubi.di.pdm.projetofinal;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import com.google.firebase.Timestamp;

import pt.ubi.di.pdm.projetofinal.data.ProdutoRepository;
import pt.ubi.di.pdm.projetofinal.model.Produto;
import pt.ubi.di.pdm.projetofinal.api.OpenFoodFactsApi;
import pt.ubi.di.pdm.projetofinal.api.ProdutoApiResposta;
import pt.ubi.di.pdm.projetofinal.databinding.ActivityAdicionarProdutoBinding;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdicionarProdutoActivity extends AppCompatActivity {

    // Nome do "extra" com que o ecrã da câmara (ecrã 3) envia o código lido
    public static final String EXTRA_CODIGO = "codigo";
    // Com o id de um produto, o ecrã serve para editar esse produto
    public static final String EXTRA_ID = "id";
    // Nome vindo do reconhecimento de imagem (Scanner)
    public static final String EXTRA_NOME = "nome";

    private static final String[] CATEGORIAS =
            {"Laticínios", "Carne / Peixe", "Legumes e fruta", "Mercearia", "Bebidas", "Outros"};
    private static final String[] AVISOS =
            {"1 dia antes", "2 dias antes", "3 dias antes", "1 semana antes"};
    private static final int[] DIAS_AVISO = {1, 2, 3, 7};

    private ActivityAdicionarProdutoBinding b;
    private int quantidade = 1;
    private Calendar dataValidade = null;   // null = ainda não escolhida
    private final OpenFoodFactsApi api = OpenFoodFactsApi.criar();
    private final ProdutoRepository repositorio = new ProdutoRepository();
    private String idEditar = null;                     // preenchido só em modo de edição
    private Timestamp dataAdicionadoOriginal = null;    // mantém-se ao editar

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityAdicionarProdutoBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        // Listas das duas caixas de escolha
        b.spinnerCategoria.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, CATEGORIAS));
        b.spinnerAviso.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, AVISOS));
        b.spinnerAviso.setSelection(indiceDias(pt.ubi.di.pdm.projetofinal.alertas.DefinicoesAlertas.diasAvisoPorDefeito(this)));

        // Se viemos da câmara, o código já vem preenchido e pesquisa-se logo
        String codigoRecebido = getIntent().getStringExtra(EXTRA_CODIGO);
        if (codigoRecebido != null) {
            b.editCodigo.setText(codigoRecebido);
            pesquisarProduto(codigoRecebido);
        }

        // Vindo do reconhecimento de imagem: só o nome
        String nomeRecebido = getIntent().getStringExtra(EXTRA_NOME);
        if (nomeRecebido != null) b.editNome.setText(nomeRecebido);

        // Modo de edição
        idEditar = getIntent().getStringExtra(EXTRA_ID);
        if (idEditar != null) {
            b.txtTitulo.setText("Editar produto");
            b.btnGuardar.setText("Guardar alterações");
            b.btnDigitalizarOutro.setVisibility(android.view.View.GONE);
            carregarParaEditar();
        }

        // Quantidade
        atualizarQuantidade();
        b.btnMenos.setOnClickListener(v -> {
            if (quantidade > 1) quantidade--;
            atualizarQuantidade();
        });
        b.btnMais.setOnClickListener(v -> {
            quantidade++;
            atualizarQuantidade();
        });

        // Data de validade: abre um calendário
        b.editData.setOnClickListener(v -> abrirCalendario());

        // Pesquisar o código escrito à mão
        b.btnPesquisar.setOnClickListener(v -> {
            String codigo = textoDe(b.editCodigo.getText());
            if (!codigoValido(codigo)) {
                b.layoutCodigo.setError("O código tem de ter 8 ou 13 dígitos");
            } else {
                b.layoutCodigo.setError(null);
                pesquisarProduto(codigo);
            }
        });

        b.btnGuardar.setOnClickListener(v -> guardar());

        b.btnDigitalizarOutro.setOnClickListener(v -> {
            startActivity(new android.content.Intent(this, ScannerActivity.class));
            finish();
        });
    }

    private void atualizarQuantidade() {
        b.txtQuantidade.setText(String.valueOf(quantidade));
        b.btnMenos.setEnabled(quantidade > 1);
    }

    private void abrirCalendario() {
        Calendar hoje = Calendar.getInstance();
        Calendar inicial = (dataValidade != null) ? dataValidade : hoje;

        DatePickerDialog dialogo = new DatePickerDialog(this, (view, ano, mes, dia) -> {
            dataValidade = Calendar.getInstance();
            dataValidade.set(ano, mes, dia, 0, 0, 0);
            dataValidade.set(Calendar.MILLISECOND, 0);
            b.editData.setText(String.format(Locale.getDefault(), "%02d/%02d/%04d", dia, mes + 1, ano));
            b.layoutData.setError(null);
        }, inicial.get(Calendar.YEAR), inicial.get(Calendar.MONTH), inicial.get(Calendar.DAY_OF_MONTH));

        // Não deixa escolher datas anteriores a hoje
        dialogo.getDatePicker().setMinDate(hoje.getTimeInMillis() - 1000);
        dialogo.show();
    }

    private boolean codigoValido(String codigo) {
        return codigo.matches("\\d{8}|\\d{13}");   // EAN-8 ou EAN-13
    }

    // ---------- API Open Food Facts ----------

    // Pede os dados do produto e preenche o formulário
    private void pesquisarProduto(String codigo) {
        b.btnPesquisar.setEnabled(false);
        b.btnPesquisar.setText("A pesquisar…");

        api.obterProduto(codigo).enqueue(new Callback<ProdutoApiResposta>() {
            @Override
            public void onResponse(Call<ProdutoApiResposta> call, Response<ProdutoApiResposta> resposta) {
                b.btnPesquisar.setEnabled(true);
                b.btnPesquisar.setText("Pesquisar");

                ProdutoApiResposta dados = resposta.body();
                if (!resposta.isSuccessful() || dados == null || dados.status != 1 || dados.product == null) {
                    Toast.makeText(AdicionarProdutoActivity.this,
                            "Produto não encontrado. Preencha os dados à mão.", Toast.LENGTH_LONG).show();
                    return;
                }

                // Nome: prefere o nome em português; junta a marca se existir
                String nome = !TextUtils.isEmpty(dados.product.nomePt) ? dados.product.nomePt : dados.product.nome;
                if (!TextUtils.isEmpty(nome)) {
                    if (!TextUtils.isEmpty(dados.product.marca)) {
                        nome += " · " + dados.product.marca.split(",")[0].trim();
                    }
                    b.editNome.setText(nome);
                    b.layoutNome.setError(null);
                }
                b.layoutPreenchido.setVisibility(android.view.View.VISIBLE);

                // Categoria: tenta adivinhar a partir das categorias da API
                b.spinnerCategoria.setSelection(categoriaDe(dados.product.categorias));
            }

            @Override
            public void onFailure(Call<ProdutoApiResposta> call, Throwable erro) {
                b.btnPesquisar.setEnabled(true);
                b.btnPesquisar.setText("Pesquisar");
                Toast.makeText(AdicionarProdutoActivity.this,
                        "Sem ligação à internet. Preencha os dados à mão.", Toast.LENGTH_LONG).show();
            }
        });
    }

    // Converte as categorias da Open Food Facts (ex.: "en:dairies") nas nossas
    private int categoriaDe(List<String> tags) {
        if (tags == null) return 5; // Outros
        String t = String.join(" ", tags);
        if (t.contains("dairies") || t.contains("milks") || t.contains("cheeses") || t.contains("yogurts")) return 0;
        if (t.contains("meats") || t.contains("fishes") || t.contains("seafood")) return 1;
        if (t.contains("fruits") || t.contains("vegetables")) return 2;
        if (t.contains("beverages")) return 4;
        if (t.contains("cereals") || t.contains("pastas") || t.contains("rices") || t.contains("snacks")
                || t.contains("canned") || t.contains("legumes") || t.contains("spreads")) return 3;
        return 5; // Outros
    }

    // ---------- Guardar ----------

    private void guardar() {
        boolean valido = true;

        String nome = textoDe(b.editNome.getText());
        if (TextUtils.isEmpty(nome)) {
            b.layoutNome.setError("Indique o nome do produto");
            valido = false;
        } else {
            b.layoutNome.setError(null);
        }

        if (dataValidade == null) {
            b.layoutData.setError("Escolha a data de validade");
            valido = false;
        }

        // O código é opcional (ex.: fruta a granel), mas se existir tem de ser válido
        String codigo = textoDe(b.editCodigo.getText());
        if (!codigo.isEmpty() && !codigoValido(codigo)) {
            b.layoutCodigo.setError("O código tem de ter 8 ou 13 dígitos");
            valido = false;
        }

        if (!valido) return;

        String local = (b.toggleLocal.getCheckedButtonId() == R.id.btnFrigorifico)
                ? "FRIGORIFICO" : "DESPENSA";
        String categoria = CATEGORIAS[b.spinnerCategoria.getSelectedItemPosition()];
        int diasAviso = DIAS_AVISO[b.spinnerAviso.getSelectedItemPosition()];

        Produto produto = new Produto(nome, codigo.isEmpty() ? null : codigo, categoria, local,
                quantidade, new Timestamp(dataValidade.getTime()), diasAviso);

        if (idEditar != null) {
            produto.id = idEditar;
            produto.dataAdicionado = dataAdicionadoOriginal;
        }

        b.btnGuardar.setEnabled(false);
        ProdutoRepository.Callback aoTerminar = new ProdutoRepository.Callback() {
            @Override
            public void onSucesso() {
                Toast.makeText(AdicionarProdutoActivity.this,
                        idEditar != null ? "Produto atualizado." : "Produto guardado.", Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onErro(Exception erro) {
                b.btnGuardar.setEnabled(true);
                Toast.makeText(AdicionarProdutoActivity.this,
                        "Não foi possível guardar: " + erro.getMessage(), Toast.LENGTH_LONG).show();
            }
        };
        if (idEditar != null) repositorio.atualizar(produto, aoTerminar);
        else repositorio.adicionar(produto, aoTerminar);
    }

    // ---------- Modo de edição ----------

    private void carregarParaEditar() {
        repositorio.obter(idEditar, new ProdutoRepository.ObterCallback() {
            @Override
            public void onProduto(pt.ubi.di.pdm.projetofinal.model.Produto p) {
                if (p == null) {
                    Toast.makeText(AdicionarProdutoActivity.this, "Produto não encontrado.", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }
                preencher(p);
            }

            @Override
            public void onErro(Exception erro) {
                Toast.makeText(AdicionarProdutoActivity.this,
                        "Erro ao carregar: " + erro.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void preencher(pt.ubi.di.pdm.projetofinal.model.Produto p) {
        b.editNome.setText(p.nome);
        b.editCodigo.setText(p.codigoBarras == null ? "" : p.codigoBarras);

        int posCategoria = CATEGORIAS.length - 1;
        for (int i = 0; i < CATEGORIAS.length; i++) {
            if (CATEGORIAS[i].equals(p.categoria)) posCategoria = i;
        }
        b.spinnerCategoria.setSelection(posCategoria);

        b.toggleLocal.check(pt.ubi.di.pdm.projetofinal.model.Produto.LOCAL_FRIGORIFICO.equals(p.local)
                ? R.id.btnFrigorifico : R.id.btnDespensa);

        quantidade = (int) p.quantidade;
        atualizarQuantidade();

        if (p.dataValidade != null) {
            dataValidade = Calendar.getInstance();
            dataValidade.setTime(p.dataValidade.toDate());
            b.editData.setText(String.format(Locale.getDefault(), "%02d/%02d/%04d",
                    dataValidade.get(Calendar.DAY_OF_MONTH), dataValidade.get(Calendar.MONTH) + 1,
                    dataValidade.get(Calendar.YEAR)));
        }
        b.spinnerAviso.setSelection(indiceDias((int) p.diasAviso));
        dataAdicionadoOriginal = p.dataAdicionado;
    }

    private static int indiceDias(int dias) {
        for (int i = 0; i < DIAS_AVISO.length; i++) {
            if (DIAS_AVISO[i] == dias) return i;
        }
        return 1;
    }

    private static String textoDe(CharSequence texto) {
        return texto == null ? "" : texto.toString().trim();
    }
}