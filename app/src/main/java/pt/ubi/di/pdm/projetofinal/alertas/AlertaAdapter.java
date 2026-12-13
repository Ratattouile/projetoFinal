package pt.ubi.di.pdm.projetofinal.alertas;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import pt.ubi.di.pdm.projetofinal.MainActivity;
import pt.ubi.di.pdm.projetofinal.R;
import pt.ubi.di.pdm.projetofinal.databinding.ItemAlertaBinding;

/** Lista de alertas do ecrã 8 (RecyclerView). */
public class AlertaAdapter extends RecyclerView.Adapter<AlertaAdapter.AlertaViewHolder> {

    private final List<Alerta> alertas = new ArrayList<>();

    public void definirAlertas(List<Alerta> novosAlertas) {
        alertas.clear();
        alertas.addAll(novosAlertas);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AlertaViewHolder onCreateViewHolder(@NonNull ViewGroup pai, int tipoVista) {
        ItemAlertaBinding binding = ItemAlertaBinding.inflate(LayoutInflater.from(pai.getContext()), pai, false);
        return new AlertaViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull AlertaViewHolder titular, int posicao) {
        titular.preencher(alertas.get(posicao));
    }

    @Override
    public int getItemCount() {
        return alertas.size();
    }

    static class AlertaViewHolder extends RecyclerView.ViewHolder {

        private final ItemAlertaBinding binding;

        AlertaViewHolder(ItemAlertaBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void preencher(Alerta alerta) {
            Context contexto = binding.getRoot().getContext();

            String prazoDesc = NotificacaoHelper.descreverPrazo(contexto, alerta.getDiasRestantes());
            binding.nomeProduto.setText(alerta.getNomeProduto() + " " + prazoDesc.toLowerCase());
            binding.localProduto.setText(NotificacaoHelper.nomeLocal(contexto, alerta.getLocal()) + " · hoje, 09:00");
            binding.etiquetaPrazo.setText(prazoDesc);

            int cor = ContextCompat.getColor(contexto, corDoAlerta(alerta.getDiasRestantes()));
            binding.etiquetaPrazo.setBackgroundTintList(ColorStateList.valueOf(cor));

            binding.getRoot().setOnClickListener(vista -> contexto.startActivity(
                    new Intent(contexto, MainActivity.class)));
        }

        private static int corDoAlerta(long diasRestantes) {
            if (diasRestantes <= 0) {
                return R.color.alerta_urgente;
            }
            if (diasRestantes <= 2) {
                return R.color.alerta_atencao;
            }
            return R.color.alerta_aviso;
        }
    }
}
