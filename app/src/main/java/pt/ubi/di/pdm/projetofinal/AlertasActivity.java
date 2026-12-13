package pt.ubi.di.pdm.projetofinal;

import android.Manifest;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import pt.ubi.di.pdm.projetofinal.data.ProdutoRepository;
import pt.ubi.di.pdm.projetofinal.databinding.ActivityAlertasBinding;
import pt.ubi.di.pdm.projetofinal.model.Produto;

// Ecrã 8 — Alertas (Elemento 3): recentes, ligar/desligar, dias de aviso por defeito e hora da verificação
public class AlertasActivity extends AppCompatActivity {

    private static final int[] DIAS = {1, 2, 3, 7};
    private static final String[] TEXTOS_DIAS = {"1 dia antes", "2 dias antes", "3 dias antes", "1 semana antes"};

    private ActivityAlertasBinding b;
    private final ProdutoRepository repositorio = new ProdutoRepository();
    private final ProdutoAdapter adapter = new ProdutoAdapter();
    private final List<Produto> frigorifico = new ArrayList<>();
    private final List<Produto> despensa = new ArrayList<>();
    private ListenerRegistration ouvirFrigorifico;
    private ListenerRegistration ouvirDespensa;

    private final ActivityResultLauncher<String> pedirPermissao =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), concedida -> {
                if (!concedida) {
                    Toast.makeText(this, "Sem permissão para notificações: não vai receber alertas.",
                            Toast.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityAlertasBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        Notificacoes.criarCanal(this);

        b.rvRecentes.setLayoutManager(new LinearLayoutManager(this));
        b.rvRecentes.setAdapter(adapter);
        adapter.setOnClick(produto -> {
            Intent i = new Intent(this, ProdutoDetalheActivity.class);
            i.putExtra(ProdutoDetalheActivity.EXTRA_ID, produto.id);
            startActivity(i);
        });

        // Ligar / desligar
        b.swAtivos.setChecked(Preferencias.ativos(this));
        b.swAtivos.setOnCheckedChangeListener((v, ligado) -> {
            Preferencias.setAtivos(this, ligado);
            AgendadorAlertas.agendar(this);
            if (ligado) pedirPermissaoNotificacoes();
        });

        // Dias de aviso por defeito (para os produtos novos)
        ArrayAdapter<String> adaptadorDias = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, TEXTOS_DIAS);
        b.spinnerDias.setAdapter(adaptadorDias);
        b.spinnerDias.setSelection(indiceDias(Preferencias.diasPadrao(this)));
        b.spinnerDias.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> pai, View vista, int posicao, long id) {
                Preferencias.setDiasPadrao(AlertasActivity.this, DIAS[posicao]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> pai) {
            }
        });

        // Hora da verificação diária
        atualizarTextoHora();
        b.txtHora.setOnClickListener(v -> new TimePickerDialog(this, (relogio, hora, minuto) -> {
            Preferencias.setHora(this, hora, minuto);
            atualizarTextoHora();
            AgendadorAlertas.agendar(this);
        }, Preferencias.hora(this), Preferencias.minuto(this), true).show());

        if (Preferencias.ativos(this)) pedirPermissaoNotificacoes();

        ouvirFrigorifico = repositorio.listarPorLocal(Produto.LOCAL_FRIGORIFICO, new ProdutoRepository.Listener() {
            @Override
            public void onProdutos(List<Produto> produtos) {
                frigorifico.clear();
                frigorifico.addAll(produtos);
                atualizarRecentes();
            }

            @Override
            public void onErro(Exception erro) {
                Toast.makeText(AlertasActivity.this, "Erro: " + erro.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
        ouvirDespensa = repositorio.listarPorLocal(Produto.LOCAL_DESPENSA, new ProdutoRepository.Listener() {
            @Override
            public void onProdutos(List<Produto> produtos) {
                despensa.clear();
                despensa.addAll(produtos);
                atualizarRecentes();
            }

            @Override
            public void onErro(Exception erro) {
                Toast.makeText(AlertasActivity.this, "Erro: " + erro.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        BarraNavegacao.configurar(this);
    }

    // "Recentes": os produtos que já estão dentro do aviso, do que expira primeiro para o que expira depois
    private void atualizarRecentes() {
        List<Produto> todos = new ArrayList<>(frigorifico);
        todos.addAll(despensa);
        List<Produto> aExpirar = new ArrayList<>();
        for (Produto p : todos) {
            if (p.aExpirar()) aExpirar.add(p);
        }
        Collections.sort(aExpirar, (x, y) -> Long.compare(x.diasAte(), y.diasAte()));
        List<Produto> recentes = aExpirar.subList(0, Math.min(5, aExpirar.size()));
        adapter.definir(new ArrayList<>(recentes));
        b.txtRecentesVazio.setVisibility(recentes.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void atualizarTextoHora() {
        b.txtHora.setText(String.format(Locale.getDefault(), "%02d:%02d",
                Preferencias.hora(this), Preferencias.minuto(this)));
    }

    private static int indiceDias(int dias) {
        for (int i = 0; i < DIAS.length; i++) {
            if (DIAS[i] == dias) return i;
        }
        return 1;
    }

    // Android 13 ou mais exige pedir permissão para mostrar notificações
    private void pedirPermissaoNotificacoes() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            pedirPermissao.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (ouvirFrigorifico != null) ouvirFrigorifico.remove();
        if (ouvirDespensa != null) ouvirDespensa.remove();
    }
}
