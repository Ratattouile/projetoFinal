package pt.ubi.di.pdm.projetofinal;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.Image;
import android.view.View;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.OptIn;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.Camera;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ExperimentalGetImage;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.core.content.ContextCompat;

import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScannerOptions;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import pt.ubi.di.pdm.projetofinal.databinding.ActivityScannerBinding;

// Ecrã 3 — Digitalizar produto (Elemento 2)
public class ScannerActivity extends AppCompatActivity {

    private ActivityScannerBinding b;

    private BarcodeScanner leitor;

    private ExecutorService executor;
    private volatile boolean codigoEncontrado = false;
    private Camera camera;              // para a lanterna
    private boolean lanterna = false;
    private String codigoDetetado;      // mostrado no painel, à espera de "Continuar"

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

        BarcodeScannerOptions opcoes = new BarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_EAN_13, Barcode.FORMAT_EAN_8)
                .build();
        leitor = BarcodeScanning.getClient(opcoes);
        executor = Executors.newSingleThreadExecutor();

        b.btnFechar.setOnClickListener(v -> finish());
        b.btnManual.setOnClickListener(v -> abrirFormulario(null));
        b.btnContinuar.setOnClickListener(v -> abrirFormulario(codigoDetetado));
        b.btnLanterna.setOnClickListener(v -> alternarLanterna());
        b.btnModoImagem.setOnClickListener(v ->
                Toast.makeText(this, "Reconhecer imagem: em breve", Toast.LENGTH_SHORT).show());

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

                ImageAnalysis analise = new ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build();
                analise.setAnalyzer(executor, this::analisarImagem);

                camara.unbindAll();
                camera = camara.bindToLifecycle(this, CameraSelector.DEFAULT_BACK_CAMERA, preview, analise);
            } catch (Exception e) {
                Toast.makeText(this, "Não foi possível abrir a câmara.", Toast.LENGTH_LONG).show();
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void semPermissao() {
        b.txtInstrucao.setText("Sem acesso à câmara. Pode introduzir o código manualmente.");
        Toast.makeText(this, "Permissão da câmara recusada.", Toast.LENGTH_LONG).show();
    }

    @OptIn(markerClass = ExperimentalGetImage.class)
    private void analisarImagem(ImageProxy imagemProxy) {
        Image img = imagemProxy.getImage();
        if (img == null || codigoEncontrado) {
            imagemProxy.close();
            return;
        }

        InputImage imagem = InputImage.fromMediaImage(img,
                imagemProxy.getImageInfo().getRotationDegrees());

        leitor.process(imagem)
                .addOnSuccessListener(codigos -> {
                    for (Barcode codigo : codigos) {
                        String valor = codigo.getRawValue();
                        if (valor != null && !codigoEncontrado) {
                            codigoEncontrado = true;
                            mostrarDetetado(valor);
                            break;
                        }
                    }
                })
                .addOnCompleteListener(tarefa -> imagemProxy.close());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
        leitor.close();
    }

    // Mostra o código lido no painel de baixo; o utilizador carrega em "Continuar"
    private void mostrarDetetado(String codigo) {
        codigoDetetado = codigo;
        b.txtCodigoDetetado.setText("Código detetado · " + codigo);
        b.painelDetetado.setVisibility(View.VISIBLE);
        b.txtInstrucao.setVisibility(View.GONE);
    }

    private void alternarLanterna() {
        if (camera == null || !camera.getCameraInfo().hasFlashUnit()) {
            Toast.makeText(this, "Este telemóvel não tem lanterna.", Toast.LENGTH_SHORT).show();
            return;
        }
        lanterna = !lanterna;
        camera.getCameraControl().enableTorch(lanterna);
    }

    // Abre o formulário (ecrã 4), com ou sem código
    private void abrirFormulario(String codigo) {
        Intent i = new Intent(this, AdicionarProdutoActivity.class);
        if (codigo != null) i.putExtra(AdicionarProdutoActivity.EXTRA_CODIGO, codigo);
        startActivity(i);
        finish();
    }
}