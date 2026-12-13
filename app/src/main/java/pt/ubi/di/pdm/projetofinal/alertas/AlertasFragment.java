package pt.ubi.di.pdm.projetofinal.alertas;

import android.Manifest;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import pt.ubi.di.pdm.projetofinal.R;
import pt.ubi.di.pdm.projetofinal.databinding.FragmentAlertasBinding;
import pt.ubi.di.pdm.projetofinal.integracao.FonteProdutos;
import pt.ubi.di.pdm.projetofinal.modelo.Produto;

public class AlertasFragment extends Fragment {

    private FragmentAlertasBinding binding;
    private AlertaAdapter adaptador;

    private final ActivityResultLauncher<String> pedirPermissaoNotificacoes =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(),
                    concedida -> atualizarAvisoPermissao());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup contentor,
                             @Nullable Bundle estadoGuardado) {
        binding = FragmentAlertasBinding.inflate(inflater, contentor, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View vista, @Nullable Bundle estadoGuardado) {
        super.onViewCreated(vista, estadoGuardado);
        Context contexto = requireContext();

        adaptador = new AlertaAdapter();
        binding.listaAlertas.setAdapter(adaptador);

        binding.switchAlertas.setChecked(DefinicoesAlertas.alertasAtivos(contexto));

        List<String> opcoesDias = new ArrayList<>();
        for (int i = 1; i <= 7; i++) {
            opcoesDias.add(i == 1 ? "1 dia antes" : i + " dias antes");
        }
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                contexto, android.R.layout.simple_spinner_item, opcoesDias);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerDiasAviso.setAdapter(spinnerAdapter);

        int diasAtuais = DefinicoesAlertas.diasAvisoPorDefeito(contexto);
        int posicao = Math.max(0, Math.min(diasAtuais - 1, opcoesDias.size() - 1));
        binding.spinnerDiasAviso.setSelection(posicao);

        binding.spinnerDiasAviso.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int dias = position + 1;
                DefinicoesAlertas.definirDiasAvisoPorDefeito(contexto, dias);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        atualizarTextoHora();

        binding.switchAlertas.setOnCheckedChangeListener((botao, ativos) -> {
            DefinicoesAlertas.definirAlertasAtivos(contexto, ativos);
            AgendadorAlertas.reagendar(contexto);
            if (ativos) {
                pedirPermissaoSeNecessario();
            }
            atualizarAvisoPermissao();
        });

        binding.botaoHora.setOnClickListener(botao -> escolherHora());
        binding.botaoVerificarAgora.setOnClickListener(botao -> verificarAgora());
        binding.botaoPermitir.setOnClickListener(botao -> abrirDefinicoesDeNotificacoes());

        pedirPermissaoSeNecessario();
    }

    @Override
    public void onResume() {
        super.onResume();
        atualizarAvisoPermissao();
        carregarAlertas();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void carregarAlertas() {
        FonteProdutos.obter().listarAtivos()
                .addOnSuccessListener(produtos -> {
                    if (binding == null) {
                        return;
                    }
                    LocalDate hoje = LocalDate.now();
                    List<Alerta> alertas = new ArrayList<>();
                    for (Produto produto : produtos) {
                        if (RegrasAlerta.deveAlertar(produto, hoje)) {
                            alertas.add(new Alerta(produto.getId(), produto.getNome(), produto.getLocal(),
                                    RegrasAlerta.diasRestantes(produto, hoje)));
                        }
                    }
                    Collections.sort(alertas, (a, b) -> Long.compare(a.getDiasRestantes(), b.getDiasRestantes()));

                    adaptador.definirAlertas(alertas);
                    binding.textoSemAlertas.setVisibility(alertas.isEmpty() ? View.VISIBLE : View.GONE);
                })
                .addOnFailureListener(erro -> {
                    if (binding != null) {
                        Toast.makeText(requireContext(), R.string.alertas_erro_produtos, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void escolherHora() {
        Context contexto = requireContext();
        int hora = DefinicoesAlertas.horaVerificacao(contexto);
        int minuto = DefinicoesAlertas.minutoVerificacao(contexto);

        new TimePickerDialog(contexto, (seletor, horaEscolhida, minutoEscolhido) -> {
            DefinicoesAlertas.definirHoraVerificacao(contexto, horaEscolhida, minutoEscolhido);
            atualizarTextoHora();
            AgendadorAlertas.reagendar(contexto);
        }, hora, minuto, true).show();
    }

    private void verificarAgora() {
        Context contexto = requireContext();
        if (!DefinicoesAlertas.alertasAtivos(contexto)) {
            Toast.makeText(contexto, R.string.alertas_ativar_primeiro, Toast.LENGTH_SHORT).show();
            return;
        }
        if (!NotificacaoHelper.notificacoesPermitidas(contexto)) {
            Toast.makeText(contexto, R.string.alertas_sem_permissao_aviso, Toast.LENGTH_SHORT).show();
            return;
        }
        AgendadorAlertas.verificarAgora(contexto);
        Toast.makeText(contexto, R.string.alertas_verificacao_pedida, Toast.LENGTH_SHORT).show();
    }

    private void atualizarTextoHora() {
        if (binding != null) {
            Context contexto = requireContext();
            binding.botaoHora.setText(String.format(Locale.getDefault(), "%02d:%02d",
                    DefinicoesAlertas.horaVerificacao(contexto),
                    DefinicoesAlertas.minutoVerificacao(contexto)));
        }
    }

    private void pedirPermissaoSeNecessario() {
        Context contexto = requireContext();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && DefinicoesAlertas.alertasAtivos(contexto)
                && !NotificacaoHelper.notificacoesPermitidas(contexto)) {
            pedirPermissaoNotificacoes.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    private void atualizarAvisoPermissao() {
        if (binding == null) {
            return;
        }
        Context contexto = requireContext();
        boolean mostrarAviso = DefinicoesAlertas.alertasAtivos(contexto)
                && !NotificacaoHelper.notificacoesPermitidas(contexto);
        binding.cartaoPermissao.setVisibility(mostrarAviso ? View.VISIBLE : View.GONE);
    }

    private void abrirDefinicoesDeNotificacoes() {
        Intent intencao = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, requireContext().getPackageName());
        startActivity(intencao);
    }
}
