package pt.ubi.di.pdm.projetofinal;

import android.content.Intent;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// Liga a barra de navegação inferior (incluída com <include layout="@layout/bottom_nav">)
public final class BarraNavegacao {

    private BarraNavegacao() {
    }

    public static void configurar(AppCompatActivity atual) {
        atual.findViewById(R.id.navHome).setOnClickListener(v -> {
            if (!(atual instanceof HomeActivity)) {
                abrir(atual, HomeActivity.class);
            }
        });
        atual.findViewById(R.id.navInventory).setOnClickListener(v -> {
            if (!(atual instanceof InventarioActivity)) {
                abrir(atual, InventarioActivity.class);
            }
        });
        atual.findViewById(R.id.fabScan).setOnClickListener(v ->
                atual.startActivity(new Intent(atual, ScannerActivity.class)));
        View.OnClickListener emBreve = v ->
                Toast.makeText(atual, "Em breve", Toast.LENGTH_SHORT).show();
        atual.findViewById(R.id.navRecipes).setOnClickListener(emBreve);
        atual.findViewById(R.id.navAlerts).setOnClickListener(emBreve);
    }

    // Vai para o ecrã sem empilhar cópias de Início e Inventário
    private static void abrir(AppCompatActivity atual, Class<?> destino) {
        Intent i = new Intent(atual, destino);
        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        atual.startActivity(i);
    }
}
