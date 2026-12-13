package pt.ubi.di.pdm.projetofinal.receitas;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

import pt.ubi.di.pdm.projetofinal.R;
import pt.ubi.di.pdm.projetofinal.databinding.ItemReceitaBinding;

/** Lista de receitas do ecrã 6 (RecyclerView). */
public class ReceitaAdapter extends RecyclerView.Adapter<ReceitaAdapter.ReceitaViewHolder> {

    /** Quem usa o adaptador é avisado quando o utilizador toca numa receita. */
    public interface AoClicarReceita {
        void aoClicar(Receita receita);
    }

    private final List<Receita> receitas = new ArrayList<>();
    private final AoClicarReceita ouvinte;

    public ReceitaAdapter(AoClicarReceita ouvinte) {
        this.ouvinte = ouvinte;
    }

    public void definirReceitas(List<Receita> novasReceitas) {
        receitas.clear();
        receitas.addAll(novasReceitas);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ReceitaViewHolder onCreateViewHolder(@NonNull ViewGroup pai, int tipoVista) {
        ItemReceitaBinding binding = ItemReceitaBinding.inflate(LayoutInflater.from(pai.getContext()), pai, false);
        return new ReceitaViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ReceitaViewHolder titular, int posicao) {
        titular.preencher(receitas.get(posicao));
    }

    @Override
    public int getItemCount() {
        return receitas.size();
    }

    class ReceitaViewHolder extends RecyclerView.ViewHolder {

        private final ItemReceitaBinding binding;

        ReceitaViewHolder(ItemReceitaBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void preencher(Receita receita) {
            Context contexto = binding.getRoot().getContext();

            binding.tituloReceita.setText(receita.getTitulo());
            Glide.with(binding.imagemReceita).load(receita.getImagemUrl()).centerCrop().into(binding.imagemReceita);

            // Segunda linha: "30 min · Faltam 2 ingredientes" ou "Tens tudo"
            StringBuilder info = new StringBuilder();
            if (receita.getTempoPreparacaoMin() > 0) {
                info.append(contexto.getString(R.string.receita_tempo, receita.getTempoPreparacaoMin()))
                        .append(" · ");
            }
            int emFalta = receita.getIngredientesEmFalta();
            if (emFalta == 0) {
                info.append(contexto.getString(R.string.receita_tens_tudo));
            } else {
                info.append(contexto.getResources().getQuantityString(R.plurals.receita_faltam, emFalta, emFalta));
            }
            binding.infoReceita.setText(info);

            // Etiqueta "Usa 2 produtos a expirar" só aparece quando a receita aproveita produtos em fim de validade
            int aExpirar = receita.getProdutosAExpirar();
            if (aExpirar > 0) {
                binding.etiquetaAExpirar.setText(
                        contexto.getResources().getQuantityString(R.plurals.receita_a_expirar, aExpirar, aExpirar));
                binding.etiquetaAExpirar.setVisibility(View.VISIBLE);
            } else {
                binding.etiquetaAExpirar.setVisibility(View.GONE);
            }

            binding.getRoot().setOnClickListener(vista -> ouvinte.aoClicar(receita));
        }
    }
}
