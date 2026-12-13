package pt.ubi.di.pdm.projetofinal.receitas;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;

import java.util.ArrayList;
import java.util.List;

import pt.ubi.di.pdm.projetofinal.R;
import pt.ubi.di.pdm.projetofinal.databinding.ActivityDetalheReceitaBinding;
import pt.ubi.di.pdm.projetofinal.databinding.ItemIngredienteBinding;
import pt.ubi.di.pdm.projetofinal.integracao.FonteProdutos;

public class DetalheReceitaActivity extends AppCompatActivity {

    public static final String EXTRA_RECEITA = "receita";

    private ActivityDetalheReceitaBinding binding;
    private Receita receita;

    @Override
    protected void onCreate(Bundle estadoGuardado) {
        super.onCreate(estadoGuardado);
        binding = ActivityDetalheReceitaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        receita = lerReceita();
        if (receita == null) {
            finish();
            return;
        }

        binding.botaoVoltar.setOnClickListener(botao -> finish());
        preencherCabecalho();
        preencherIngredientes();
        preencherPassos();
        configurarBotaoCozinhei();
    }

    @SuppressWarnings("deprecation")
    private Receita lerReceita() {
        return (Receita) getIntent().getSerializableExtra(EXTRA_RECEITA);
    }

    private void preencherCabecalho() {
        binding.tituloReceita.setText(receita.getTitulo());
        Glide.with(this).load(receita.getImagemUrl()).centerCrop().into(binding.imagemReceita);

        List<String> partes = new ArrayList<>();
        if (receita.getTempoPreparacaoMin() > 0) {
            partes.add(getString(R.string.receita_tempo, receita.getTempoPreparacaoMin()));
        }
        if (receita.getPorcoes() > 0) {
            partes.add(receita.getPorcoes() + " pessoas");
        }
        partes.add("Fácil");

        binding.infoReceita.setText(String.join(" · ", partes));
        binding.infoReceita.setVisibility(partes.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void preencherIngredientes() {
        LayoutInflater inflater = LayoutInflater.from(this);
        binding.listaIngredientes.removeAllViews();

        for (IngredienteReceita ingrediente : receita.getIngredientes()) {
            ItemIngredienteBinding item = ItemIngredienteBinding.inflate(inflater, binding.listaIngredientes, false);

            item.textoIngrediente.setText(ingrediente.getTexto());
            item.simbolo.setText("✓");
            item.simbolo.setTextColor(Color.parseColor("#1B5E20"));

            String local = "Frigorífico";
            String pillTexto = "—";
            boolean isSolidBlackPill = false;

            if (ingrediente.getSituacao() == IngredienteReceita.EM_CASA) {
                int dias = ingrediente.getDiasParaExpirar();
                if (dias <= 1) {
                    pillTexto = "Amanhã";
                    isSolidBlackPill = true;
                } else {
                    pillTexto = dias + " dias";
                }
            } else if (ingrediente.getSituacao() == IngredienteReceita.EM_FALTA) {
                pillTexto = "Em falta";
                item.simbolo.setText("✗");
                item.simbolo.setTextColor(Color.parseColor("#C62828"));
            } else {
                local = "Despensa";
                pillTexto = "—";
            }

            item.textoLocal.setText(local);
            item.textoEstado.setText(pillTexto);

            if (isSolidBlackPill) {
                item.textoEstado.setBackgroundResource(R.drawable.bg_pill_solid);
                item.textoEstado.setTextColor(Color.WHITE);
            } else {
                item.textoEstado.setBackgroundResource(R.drawable.bg_pill_outlined);
                item.textoEstado.setTextColor(ContextCompat.getColor(this, android.R.color.tab_indicator_text));
            }

            binding.listaIngredientes.addView(item.getRoot());
        }
    }

    private void preencherPassos() {
        List<String> passos = receita.getPassos();
        binding.textoSemPassos.setVisibility(passos.isEmpty() ? View.VISIBLE : View.GONE);
        binding.notaIdioma.setVisibility(passos.isEmpty() ? View.GONE : View.VISIBLE);

        for (int i = 0; i < passos.size(); i++) {
            TextView texto = new TextView(this);
            texto.setText(getString(R.string.detalhe_receita_passo, i + 1, passos.get(i)));
            texto.setTextSize(15);
            texto.setPadding(0, 0, 0, dp(10));
            binding.listaPassos.addView(texto);
        }
    }

    private void configurarBotaoCozinhei() {
        final List<String> idsProdutos = receita.idsProdutosUsados();

        if (idsProdutos.isEmpty()) {
            binding.botaoCozinhei.setEnabled(false);
            binding.textoSemProdutos.setVisibility(View.VISIBLE);
            return;
        }

        binding.botaoCozinhei.setOnClickListener(botao -> new AlertDialog.Builder(this)
                .setTitle(R.string.cozinhei_titulo)
                .setMessage(getString(R.string.cozinhei_mensagem, idsProdutos.size()))
                .setNegativeButton(R.string.cozinhei_cancelar, null)
                .setPositiveButton(R.string.cozinhei_confirmar,
                        (dialogo, qual) -> marcarProdutosComoConsumidos(idsProdutos))
                .show());
    }

    private void marcarProdutosComoConsumidos(List<String> idsProdutos) {
        binding.botaoCozinhei.setEnabled(false);

        FonteProdutos fonte = FonteProdutos.obter();
        List<Task<Void>> tarefas = new ArrayList<>();
        for (String idProduto : idsProdutos) {
            tarefas.add(fonte.marcarComoConsumido(idProduto));
        }

        Tasks.whenAll(tarefas)
                .addOnSuccessListener(resultado -> {
                    Toast.makeText(this, R.string.cozinhei_sucesso, Toast.LENGTH_LONG).show();
                    setResult(RESULT_OK);
                    finish();
                })
                .addOnFailureListener(erro -> {
                    binding.botaoCozinhei.setEnabled(true);
                    Toast.makeText(this, R.string.cozinhei_erro, Toast.LENGTH_LONG).show();
                });
    }

    private int dp(int valor) {
        return Math.round(valor * getResources().getDisplayMetrics().density);
    }
}
