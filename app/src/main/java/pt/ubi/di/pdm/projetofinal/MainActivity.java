package pt.ubi.di.pdm.projetofinal;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import pt.ubi.di.pdm.projetofinal.alertas.AlertasFragment;
import pt.ubi.di.pdm.projetofinal.receitas.ReceitasFragment;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle estadoGuardado) {
        super.onCreate(estadoGuardado);
        setContentView(R.layout.activity_main);

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_receitas) {
                mostrar(new ReceitasFragment());
                return true;
            } else if (id == R.id.nav_alertas) {
                mostrar(new AlertasFragment());
                return true;
            }
            return false;
        });

        if (estadoGuardado == null) {
            bottomNav.setSelectedItemId(R.id.nav_receitas);
        }
    }

    private void mostrar(Fragment fragmento) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.contentor, fragmento)
                .commit();
    }
}
