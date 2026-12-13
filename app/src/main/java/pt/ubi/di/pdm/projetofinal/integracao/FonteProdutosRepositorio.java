package pt.ubi.di.pdm.projetofinal.integracao;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.TaskCompletionSource;

import java.util.List;

import pt.ubi.di.pdm.projetofinal.data.ProdutoRepository;
import pt.ubi.di.pdm.projetofinal.model.Produto;

/**
 * Implementação real da FonteProdutos: lê e escreve através do ProdutoRepository do Elemento 1
 * (Firestore, users/{uid}/produtos). É a única classe do Elemento 3 que fala com o repositório.
 */
public class FonteProdutosRepositorio implements FonteProdutos {

    private final ProdutoRepository repositorio = new ProdutoRepository();

    @Override
    public Task<List<Produto>> listarAtivos() {
        TaskCompletionSource<List<Produto>> origem = new TaskCompletionSource<>();
        repositorio.listarAtivos(new ProdutoRepository.ListaCallback() {
            @Override
            public void onLista(List<Produto> produtos) {
                origem.setResult(produtos);
            }

            @Override
            public void onErro(Exception erro) {
                origem.setException(erro);
            }
        });
        return origem.getTask();
    }

    @Override
    public Task<Void> marcarComoConsumido(String idProduto) {
        TaskCompletionSource<Void> origem = new TaskCompletionSource<>();
        repositorio.atualizarEstado(idProduto, Produto.ESTADO_CONSUMIDO, new ProdutoRepository.Callback() {
            @Override
            public void onSucesso() {
                origem.setResult(null);
            }

            @Override
            public void onErro(Exception erro) {
                origem.setException(erro);
            }
        });
        return origem.getTask();
    }
}
