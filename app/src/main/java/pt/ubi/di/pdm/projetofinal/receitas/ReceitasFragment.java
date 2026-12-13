package pt.ubi.di.pdm.projetofinal.receitas;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;
import java.util.List;

import pt.ubi.di.pdm.projetofinal.R;
import pt.ubi.di.pdm.projetofinal.databinding.FragmentReceitasBinding;
import pt.ubi.di.pdm.projetofinal.integracao.FonteProdutos;
import pt.ubi.di.pdm.projetofinal.modelo.Produto;

/**
 * Ecrã 6 — Receitas sugeridas.
 * Lista as receitas que se podem fazer com os produtos do inventário, ordenadas pelas que usam
 * mais produtos perto do fim da validade, com os filtros "A expirar primeiro", "Tenho tudo"
 * e "Até 20 min".
 */
public class ReceitasFragment extends Fragment {

    private FragmentReceitasBinding binding;
    private ReceitaAdapter adaptador;
    private ReceitaRepository repositorio;

    /** Todas as receitas devolvidas pela API; os filtros só escolhem quais mostrar. */
    private List<Receita> todasAsReceitas = new ArrayList<>();

    /** Abre o detalhe e fica à espera de saber se o utilizador cozinhou a receita. */
    private final ActivityResultLauncher<Intent> abrirDetalhe = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            resultado -> {
                // Se cozinhou, o inventário mudou: pedir sugestões novas
                if (resultado.getResultCode() == Activity.RESULT_OK && binding != null) {
                    carregarReceitas();
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup contentor,
                             @Nullable Bundle estadoGuardado) {
        binding = FragmentReceitasBinding.inflate(inflater, contentor, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View vista, @Nullable Bundle estadoGuardado) {
        super.onViewCreated(vista, estadoGuardado);

        repositorio = new ReceitaRepository(requireContext());
        adaptador = new ReceitaAdapter(this::abrirDetalheDaReceita);
        binding.listaReceitas.setAdapter(adaptador);

        // Qualquer alteração aos filtros volta a ordenar e filtrar a lista
        CompoundButton.OnCheckedChangeListener aoMudarFiltro = (botao, marcado) -> mostrarReceitasFiltradas();
        binding.chipAExpirar.setOnCheckedChangeListener(aoMudarFiltro);
        binding.chipTenhoTudo.setOnCheckedChangeListener(aoMudarFiltro);
        binding.chipAte20Min.setOnCheckedChangeListener(aoMudarFiltro);

        binding.botaoTentarNovamente.setOnClickListener(botao -> carregarReceitas());

        carregarReceitas();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    // ------------------------------------------------------------------
    // Carregar e mostrar receitas
    // ------------------------------------------------------------------

    private void carregarReceitas() {
        mostrarCarregamento();

        FonteProdutos.obter().listarAtivos()
                .addOnSuccessListener(produtos -> {
                    if (binding == null) {
                        return;   // o ecrã já foi fechado
                    }
                    if (produtos.isEmpty()) {
                        todasAsReceitas = new ArrayList<>();
                        mostrarMensagem(getString(R.string.receitas_sem_produtos), false);
                        return;
                    }
                    pedirReceitas(produtos);
                })
                .addOnFailureListener(erro -> {
                    if (binding != null) {
                        mostrarMensagem(getString(R.string.receitas_erro_produtos), true);
                    }
                });
    }

    private void pedirReceitas(List<Produto> produtos) {
        repositorio.procurarReceitas(produtos, new Retorno<List<Receita>>() {
            @Override
            public void aoSucesso(List<Receita> receitas) {
                if (binding == null) {
                    return;
                }
                todasAsReceitas = receitas;
                mostrarReceitasFiltradas();
            }

            @Override
            public void aoErro(String mensagem) {
                if (binding != null) {
                    mostrarMensagem(mensagem, true);
                }
            }
        });
    }

    private void mostrarReceitasFiltradas() {
        if (binding == null) {
            return;
        }
        List<Receita> lista = OrdenadorReceitas.ordenarEFiltrar(
                todasAsReceitas,
                binding.chipAExpirar.isChecked(),
                binding.chipTenhoTudo.isChecked(),
                binding.chipAte20Min.isChecked());

        if (lista.isEmpty()) {
            int mensagem = todasAsReceitas.isEmpty()
                    ? R.string.receitas_nenhuma
                    : R.string.receitas_nenhuma_com_filtros;
            mostrarMensagem(getString(mensagem), false);
        } else {
            adaptador.definirReceitas(lista);
            mostrarLista();
        }
    }

    private void abrirDetalheDaReceita(Receita receita) {
        Intent intencao = new Intent(requireContext(), DetalheReceitaActivity.class);
        intencao.putExtra(DetalheReceitaActivity.EXTRA_RECEITA, receita);
        abrirDetalhe.launch(intencao);
    }

    // ------------------------------------------------------------------
    // Estados do ecrã: a carregar, lista ou mensagem
    // ------------------------------------------------------------------

    private void mostrarCarregamento() {
        binding.barraProgresso.setVisibility(View.VISIBLE);
        binding.listaReceitas.setVisibility(View.GONE);
        binding.zonaMensagem.setVisibility(View.GONE);
    }

    private void mostrarLista() {
        binding.barraProgresso.setVisibility(View.GONE);
        binding.listaReceitas.setVisibility(View.VISIBLE);
        binding.zonaMensagem.setVisibility(View.GONE);
    }

    private void mostrarMensagem(String texto, boolean comBotaoTentarNovamente) {
        binding.barraProgresso.setVisibility(View.GONE);
        binding.listaReceitas.setVisibility(View.GONE);
        binding.zonaMensagem.setVisibility(View.VISIBLE);
        binding.textoEstado.setText(texto);
        binding.botaoTentarNovamente.setVisibility(comBotaoTentarNovamente ? View.VISIBLE : View.GONE);
    }
}
