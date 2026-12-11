package pt.ubi.di.pdm.projetofinal;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.core.content.ContextCompat;

import com.google.common.util.concurrent.ListenableFuture;

import pt.ubi.di.pdm.projetofinal.databinding.ActivityScannerBinding;

// Ecrã 3 — Digitalizar produto (Elemento 2)
public class ScannerActivity extends AppCompatActivity {

    private ActivityScannerBinding b;

    // Pede a permissão da câmara e recebe a resposta do utilizador
    private final ActivityResultLauncher<String> pedirPermissao =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), concedida -> {
                if (concedida) iniciarCamara();
                else semPermissao();
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityScannerBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        b.btnFechar.setOnClickListener(v -> finish());
        b.btnManual.setOnClickListener(v -> abrirFormulario(null));

        // Já tem permissão? Liga a câmara. Senão, pede-a.
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            iniciarCamara();
        } else {
            pedirPermissao.launch(Manifest.permission.CAMERA);
        }
    }

    // Liga a câmara traseira e mostra a imagem no PreviewView
    private void iniciarCamara() {
        ListenableFuture<ProcessCameraProvider> futuro = ProcessCameraProvider.getInstance(this);
        futuro.addListener(() -> {
            try {
                ProcessCameraProvider camara = futuro.get();

                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(b.previewView.getSurfaceProvider());

                camara.unbindAll();
                // Liga a câmara ao ciclo de vida do ecrã: desliga-se sozinha ao sair
                camara.bindToLifecycle(this, CameraSelector.DEFAULT_BACK_CAMERA, preview);
            } catch (Exception e) {
                Toast.makeText(this, "Não foi possível abrir a câmara.", Toast.LENGTH_LONG).show();
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void semPermissao() {
        b.txtInstrucao.setText("Sem acesso à câmara. Pode introduzir o código manualmente.");
        Toast.makeText(this, "Permissão da câmara recusada.", Toast.LENGTH_LONG).show();
    }

    // Abre o formulário (ecrã 4), com ou sem código
    private void abrirFormulario(String codigo) {
        Intent i = new Intent(this, AdicionarProdutoActivity.class);
        if (codigo != null) i.putExtra(AdicionarProdutoActivity.EXTRA_CODIGO, codigo);
        startActivity(i);
        finish();
    }
}