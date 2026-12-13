package pt.ubi.di.pdm.projetofinal;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import pt.ubi.di.pdm.projetofinal.model.Receita;

// Lista de sugestões de receitas (ecrã 6)
public class ReceitaAdapter extends RecyclerView.Adapter<ReceitaAdapter.VH> {

    public interface OnClick {
        void onClick(Receita receita);
    }

    private final List<Receita> itens = new ArrayList<>();
    private OnClick onClick;

    public void setOnClick(OnClick onClick) {
        this.onClick = onClick;
    }

    public void definir(List<Receita> novas) {
        itens.clear();
        itens.addAll(novas);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_receita, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int posicao) {
        Receita r = itens.get(posicao);
        h.nome.setText(r.nome);
        if (r.produtosUsados.isEmpty()) {
            h.usa.setText("Sem produtos a expirar");
            h.usa.setTextColor(0xFF666666);
        } else {
            h.usa.setText("Usa: " + String.join(", ", r.produtosUsados));
            h.usa.setTextColor(0xFF1E6E49);
        }
        h.itemView.setOnClickListener(v -> {
            if (onClick != null) onClick.onClick(r);
        });
    }

    @Override
    public int getItemCount() {
        return itens.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView nome;
        final TextView usa;

        VH(View v) {
            super(v);
            nome = v.findViewById(R.id.txtReceitaNome);
            usa = v.findViewById(R.id.txtReceitaUsa);
        }
    }
}
