package pt.ubi.di.pdm.projetofinal;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.Timestamp;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import pt.ubi.di.pdm.projetofinal.model.Produto;

// Lista de produtos (Inventário e Início). Etiqueta de urgência: Hoje, Amanhã, X dias.
public class ProdutoAdapter extends RecyclerView.Adapter<ProdutoAdapter.VH> {

    public interface OnClick {
        void onClick(Produto produto);
    }

    private final List<Produto> itens = new ArrayList<>();
    private OnClick onClick;

    public void setOnClick(OnClick onClick) {
        this.onClick = onClick;
    }

    public void definir(List<Produto> novos) {
        itens.clear();
        itens.addAll(novos);
        notifyDataSetChanged();
    }

    public static String textoUrgencia(long dias) {
        if (dias < 0) return "Expirado";
        if (dias == 0) return "Hoje";
        if (dias == 1) return "Amanhã";
        return dias + " dias";
    }

    // Formata uma data (null -> padrão)
    public static String data(Timestamp t, String padrao, String vazio) {
        if (t == null) return vazio;
        return new SimpleDateFormat(padrao, Locale.getDefault()).format(t.toDate());
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_produto, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int posicao) {
        Produto p = itens.get(posicao);
        long dias = p.diasAte();
        h.nome.setText(p.nome);
        h.detalhe.setText(p.quantidade + " un. · val. " + data(p.dataValidade, "dd/MM", "—"));
        h.urgencia.setText(textoUrgencia(dias));

        // Hoje e amanhã em preto (como no wireframe); o resto em contorno
        boolean urgente = dias <= 1;
        h.urgencia.setBackgroundResource(urgente ? R.drawable.bg_pill_black : R.drawable.bg_pill_outline);
        h.urgencia.setTextColor(urgente ? 0xFFFFFFFF : 0xFF000000);

        h.itemView.setOnClickListener(v -> {
            if (onClick != null) onClick.onClick(p);
        });
    }

    @Override
    public int getItemCount() {
        return itens.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView nome;
        final TextView detalhe;
        final TextView urgencia;

        VH(View v) {
            super(v);
            nome = v.findViewById(R.id.txtNome);
            detalhe = v.findViewById(R.id.txtDetalhe);
            urgencia = v.findViewById(R.id.txtUrgencia);
        }
    }
}
