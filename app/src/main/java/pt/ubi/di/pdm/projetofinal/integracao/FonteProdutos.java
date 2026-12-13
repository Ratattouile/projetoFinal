package pt.ubi.di.pdm.projetofinal.integracao;

import com.google.android.gms.tasks.Task;

import java.util.List;

import pt.ubi.di.pdm.projetofinal.model.Produto;

/**
 * Ponto único por onde o código do Elemento 3 (alertas e receitas) lê e altera produtos.
 *
 * Regra de ouro da divisão do trabalho: só o Elemento 1 fala diretamente com o Firestore,
 * através do ProdutoRepository. Esta interface esconde esse repositório, por isso:
 *  - enquanto o repositório não está pronto, usa-se a FonteProdutosTeste (produtos inventados);
 *  - depois da integração, troca-se UMA linha (método obter()) e tudo passa a usar dados reais.
 */
public interface FonteProdutos {

    /** Devolve, uma única vez (sem ficar à escuta de alterações), os produtos com estado "ATIVO". */
    Task<List<Produto>> listarAtivos();

    /** Muda o estado do produto para "CONSUMIDO". */
    Task<Void> marcarComoConsumido(String idProduto);

    /**
     * Devolve a fonte de produtos usada pelos ecrãs e pelo Worker.
     *
     * Integrado: lê e escreve através do ProdutoRepository do Elemento 1 (Firestore).
     */
    static FonteProdutos obter() {
        return new FonteProdutosRepositorio();
    }
}