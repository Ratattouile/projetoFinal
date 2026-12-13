package pt.ubi.di.pdm.projetofinal.data;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

import pt.ubi.di.pdm.projetofinal.model.Produto;

// Único sítio que fala diretamente com o Firestore (Elemento 1).
// Os outros ecrãs usam só estes métodos.
public class ProdutoRepository {

    public interface Callback {
        void onSucesso();
        void onErro(Exception erro);
    }

    public interface ObterCallback {
        void onProduto(Produto produto);   // null se não existir
        void onErro(Exception erro);
    }

    public interface Listener {
        void onProdutos(List<Produto> produtos);
        void onErro(Exception erro);
    }

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    // users/{uid}/produtos — null se ainda não houver utilizador com sessão iniciada
    private CollectionReference colecao() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return null;
        return db.collection("users").document(user.getUid()).collection("produtos");
    }

    private static Exception semSessao() {
        return new IllegalStateException("Sem utilizador com sessão iniciada");
    }

    public void adicionar(Produto produto, Callback callback) {
        CollectionReference col = colecao();
        if (col == null) {
            callback.onErro(semSessao());
            return;
        }
        col.add(produto)
                .addOnSuccessListener(ref -> callback.onSucesso())
                .addOnFailureListener(callback::onErro);
    }

    public void obter(String id, ObterCallback callback) {
        CollectionReference col = colecao();
        if (col == null) {
            callback.onErro(semSessao());
            return;
        }
        col.document(id).get()
                .addOnSuccessListener(doc -> {
                    Produto p = doc.exists() ? doc.toObject(Produto.class) : null;
                    if (p != null) p.id = doc.getId();
                    callback.onProduto(p);
                })
                .addOnFailureListener(callback::onErro);
    }

    public void atualizarEstado(String id, String estado, Callback callback) {
        CollectionReference col = colecao();
        if (col == null) {
            callback.onErro(semSessao());
            return;
        }
        col.document(id).update("estado", estado)
                .addOnSuccessListener(v -> callback.onSucesso())
                .addOnFailureListener(callback::onErro);
    }

    public void apagar(String id, Callback callback) {
        CollectionReference col = colecao();
        if (col == null) {
            callback.onErro(semSessao());
            return;
        }
        col.document(id).delete()
                .addOnSuccessListener(v -> callback.onSucesso())
                .addOnFailureListener(callback::onErro);
    }

    // Lista em tempo real os produtos ativos de um local, por validade.
    // Devolve o registo para ser removido (remove()) quando o ecrã fechar.
    public ListenerRegistration listarPorLocal(String local, Listener listener) {
        CollectionReference col = colecao();
        if (col == null) {
            listener.onErro(semSessao());
            return null;
        }
        Query query = col.whereEqualTo("local", local)
                .whereEqualTo("estado", Produto.ESTADO_ATIVO)
                .orderBy("dataValidade", Query.Direction.ASCENDING);
        return query.addSnapshotListener((snapshot, erro) -> {
            if (erro != null) {
                listener.onErro(erro);
                return;
            }
            List<Produto> lista = new ArrayList<>();
            if (snapshot != null) {
                for (DocumentSnapshot doc : snapshot.getDocuments()) {
                    Produto p = doc.toObject(Produto.class);
                    if (p != null) {
                        p.id = doc.getId();
                        lista.add(p);
                    }
                }
            }
            listener.onProdutos(lista);
        });
    }
}
