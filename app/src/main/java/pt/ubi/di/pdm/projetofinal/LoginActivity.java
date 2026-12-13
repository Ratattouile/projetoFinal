package pt.ubi.di.pdm.projetofinal;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

import pt.ubi.di.pdm.projetofinal.databinding.ActivityLoginBinding;

// Ecrã de login / registo (Firebase Authentication, email e palavra-passe)
public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding b;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        auth = FirebaseAuth.getInstance();

        // Já tinha sessão iniciada? Vai direto para o Início
        if (auth.getCurrentUser() != null) {
            irParaHome();
            return;
        }

        b = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        b.btnEntrar.setOnClickListener(v -> autenticar(false));
        b.btnRegistar.setOnClickListener(v -> autenticar(true));
    }

    private void autenticar(boolean registar) {
        String email = textoDe(b.editEmail.getText());
        String password = textoDe(b.editPassword.getText());

        if (TextUtils.isEmpty(email)) {
            b.layoutEmail.setError("Indique o email");
            return;
        }
        b.layoutEmail.setError(null);

        if (password.length() < 6) {
            b.layoutPassword.setError("A palavra-passe tem de ter pelo menos 6 caracteres");
            return;
        }
        b.layoutPassword.setError(null);

        setBotoesAtivos(false);
        Task<AuthResult> tarefa = registar
                ? auth.createUserWithEmailAndPassword(email, password)
                : auth.signInWithEmailAndPassword(email, password);

        tarefa.addOnSuccessListener(resultado -> irParaHome())
                .addOnFailureListener(erro -> {
                    setBotoesAtivos(true);
                    Toast.makeText(this, "Não foi possível entrar: " + erro.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void setBotoesAtivos(boolean ativos) {
        b.btnEntrar.setEnabled(ativos);
        b.btnRegistar.setEnabled(ativos);
    }

    private void irParaHome() {
        startActivity(new Intent(this, HomeActivity.class));
        finish();
    }

    private static String textoDe(CharSequence texto) {
        return texto == null ? "" : texto.toString().trim();
    }
}
