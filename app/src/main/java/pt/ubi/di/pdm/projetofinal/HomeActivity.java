package pt.ubi.di.pdm.projetofinal;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.List;

import pt.ubi.di.pdm.projetofinal.data.ProdutoRepository;
import pt.ubi.di.pdm.projetofinal.model.Produto;

// Ecrã 1 — Início (Elemento 1)
public class HomeActivity extends AppCompatActivity {

    private final ProdutoRepository repositorio = new ProdutoRepository();
    private ListenerRegistration ouvirFrigorifico;
    private ListenerRegistration ouvirDespensa;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        TextView tvUser = findViewById(R.id.tvUserName);
        if (user != null && user.getEmail() != null) tvUser.setText(user.getEmail());

        TextView tvFrigorifico = findViewById(R.id.tvFridgeSummary);
        TextView tvDespensa = findViewById(R.id.tvPantrySummary);

        ouvirFrigorifico = repositorio.listarPorLocal(Produto.LOCAL_FRIGORIFICO,
                new ProdutoRepository.Listener() {
                    @Override
                    public void onProdutos(List<Produto> produtos) {
                        tvFrigorifico.setText(resumo(produtos));
                    }

                    @Override
                    public void onErro(Exception erro) {
                        tvFrigorifico.setText("Não foi possível carregar");
                    }
                });

        ouvirDespensa = repositorio.listarPorLocal(Produto.LOCAL_DESPENSA,
                new ProdutoRepository.Listener() {
                    @Override
                    public void onProdutos(List<Produto> produtos) {
                        tvDespensa.setText(resumo(produtos));
                    }

                    @Override
                    public void onErro(Exception erro) {
                        tvDespensa.setText("Não foi possível carregar");
                    }
                });

        // Barra inferior
        findViewById(R.id.navInventory).setOnClickListener(v ->
                startActivity(new Intent(this, InventarioActivity.class)));
        findViewById(R.id.fabScan).setOnClickListener(v ->
                startActivity(new Intent(this, ScannerActivity.class)));
        findViewById(R.id.navRecipes).setOnClickListener(v -> emBreve());
        findViewById(R.id.navAlerts).setOnClickListener(v -> emBreve());
    }

    private void emBreve() {
        Toast.makeText(this, "Em breve", Toast.LENGTH_SHORT).show();
    }

    private static String resumo(List<Produto> produtos) {
        int aExpirar = 0;
        for (Produto p : produtos) {
            if (p.aExpirar()) aExpirar++;
        }
        return produtos.size() + " produtos · " + aExpirar + " a expirar";
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (ouvirFrigorifico != null) ouvirFrigorifico.remove();
        if (ouvirDespensa != null) ouvirDespensa.remove();
    }
}
