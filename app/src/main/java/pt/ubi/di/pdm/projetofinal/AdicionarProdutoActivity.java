package pt.ubi.di.pdm.projetofinal;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import pt.ubi.di.pdm.projetofinal.databinding.ActivityAdicionarProdutoBinding;

import java.util.Calendar;
import java.util.Locale;

public class AdicionarProdutoActivity extends AppCompatActivity {

    // Nome do "extra" com que o ecrã da câmara (ecrã 3) envia o código lido
    public static final String EXTRA_CODIGO = "codigo";

    private static final String[] CATEGORIAS =
            {"Laticínios", "Carne / Peixe", "Legumes e fruta", "Mercearia", "Bebidas", "Outros"};
    private static final String[] AVISOS =
            {"1 dia antes", "2 dias antes", "3 dias antes", "1 semana antes"};
    private static final int[] DIAS_AVISO = {1, 2, 3, 7};

    private ActivityAdicionarProdutoBinding b;
    private int quantidade = 1;
    private Calendar dataValidade = null;   // null = ainda não escolhida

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
        b.spinnerAviso.setSelection(1); // "2 dias antes" por defeito

        // Se viemos da câmara, o código já vem preenchido e pesquisa-se logo
        String codigoRecebido = getIntent().getStringExtra(EXTRA_CODIGO);
        if (codigoRecebido != null) {
            b.editCodigo.setText(codigoRecebido);
            pesquisarProduto(codigoRecebido);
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

        // Para já volta atrás; no passo 3 vai abrir o ecrã da câmara
        b.btnDigitalizarOutro.setOnClickListener(v -> finish());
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

    // PASSO 2: aqui vai entrar o pedido à API da Open Food Facts (Retrofit)
    private void pesquisarProduto(String codigo) {
        Toast.makeText(this, "Pesquisar " + codigo + " na API (passo 2)", Toast.LENGTH_SHORT).show();
    }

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

        // PASSO 5: trocar este Toast pelo repositorio.adicionar(...) do Elemento 1
        Toast.makeText(this,
                "Guardado (teste): " + nome + " · " + categoria + " · " + local + " · " + quantidade
                        + " · " + b.editData.getText() + " · aviso " + diasAviso + " dias",
                Toast.LENGTH_LONG).show();
        finish();
    }

    private static String textoDe(CharSequence texto) {
        return texto == null ? "" : texto.toString().trim();
    }
}