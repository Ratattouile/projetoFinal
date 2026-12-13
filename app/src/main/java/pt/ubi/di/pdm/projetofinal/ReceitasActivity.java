package pt.ubi.di.pdm.projetofinal;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

// Ecrã 6 — Receitas (fragmento dos colegas dentro da barra partilhada)
public class ReceitasActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fragmento);
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.contentor, new pt.ubi.di.pdm.projetofinal.receitas.ReceitasFragment())
                    .commit();
        }
        BarraNavegacao.configurar(this);
    }
}
