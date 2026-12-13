package pt.ubi.di.pdm.projetofinal.integracao;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.Timestamp;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import pt.ubi.di.pdm.projetofinal.modelo.Produto;

/**
 * Fonte com produtos inventados, para testar os alertas e as receitas sem depender do Firestore
 * (a divisão do trabalho prevê isto enquanto o ProdutoRepository do Elemento 1 não está pronto).
 *
 * As validades são relativas a hoje, por isso há sempre produtos a expirar quando se testa.
 * Os dados ficam só em memória: ao fechar a aplicação voltam ao estado inicial.
 */
public class FonteProdutosTeste implements FonteProdutos {

    private static final List<Produto> PRODUTOS = criarProdutosDeTeste();

    @Override
    public Task<List<Produto>> listarAtivos() {
        List<Produto> ativos = new ArrayList<>();
        for (Produto produto : PRODUTOS) {
            if ("ATIVO".equals(produto.getEstado())) {
                ativos.add(produto);
            }
        }
        return Tasks.forResult(ativos);
    }

    @Override
    public Task<Void> marcarComoConsumido(String idProduto) {
        for (Produto produto : PRODUTOS) {
            if (produto.getId().equals(idProduto)) {
                produto.setEstado("CONSUMIDO");
            }
        }
        return Tasks.forResult(null);
    }

    private static List<Produto> criarProdutosDeTeste() {
        List<Produto> lista = new ArrayList<>();
        // id, nome, categoria, local, dias até à validade, quantidade
        lista.add(criar("t01", "Leite UHT meio-gordo", "Laticínios", "FRIGORIFICO", 0, 1));
        lista.add(criar("t02", "Iogurte natural", "Laticínios", "FRIGORIFICO", 1, 4));
        lista.add(criar("t03", "Ovos classe M", "Mercearia", "FRIGORIFICO", 3, 6));
        lista.add(criar("t04", "Peito de frango", "Carne/Peixe", "FRIGORIFICO", 2, 1));
        lista.add(criar("t05", "Tomate", "Legumes e fruta", "FRIGORIFICO", 3, 4));
        lista.add(criar("t06", "Queijo flamengo", "Laticínios", "FRIGORIFICO", 7, 1));
        lista.add(criar("t07", "Fiambre de peru", "Carne/Peixe", "FRIGORIFICO", -1, 1));   // já expirado
        lista.add(criar("t08", "Cebola", "Legumes e fruta", "DESPENSA", 10, 3));
        lista.add(criar("t09", "Arroz agulha", "Mercearia", "DESPENSA", 200, 1));
        lista.add(criar("t10", "Massa esparguete", "Mercearia", "DESPENSA", 300, 1));
        lista.add(criar("t11", "Atum em lata", "Mercearia", "DESPENSA", 400, 2));
        return lista;
    }

    private static Produto criar(String id, String nome, String categoria, String local,
                                 int diasAteValidade, int quantidade) {
        Produto produto = new Produto();
        produto.setId(id);
        produto.setNome(nome);
        produto.setCategoria(categoria);
        produto.setLocal(local);
        produto.setQuantidade(quantidade);
        produto.setDataValidade(new Timestamp(dataDaquiA(diasAteValidade)));
        produto.setDiasAviso(3);
        produto.setDataAdicionado(new Timestamp(new Date()));
        produto.setEstado("ATIVO");
        return produto;
    }

    /** Data (à meia-noite, hora local) daqui a "dias" dias. */
    private static Date dataDaquiA(int dias) {
        return Date.from(LocalDate.now().plusDays(dias).atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
}
