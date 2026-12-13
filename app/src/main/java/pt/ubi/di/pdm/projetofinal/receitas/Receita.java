package pt.ubi.di.pdm.projetofinal.receitas;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Uma receita sugerida (ecrãs 6 e 7).
 *
 * Implementa Serializable para ser enviada entre ecrãs num Intent, e é convertida em JSON (Gson)
 * para a cache de receitas.
 */
public class Receita implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;                          // identificador da receita na API
    private String titulo;
    private String imagemUrl;
    private int tempoPreparacaoMin;          // 0 se a API não indicar
    private int porcoes;                     // 0 se a API não indicar
    private int ingredientesUsados;          // ingredientes da receita que existem em casa
    private int ingredientesEmFalta;         // ingredientes da receita que faltam em casa
    private int produtosAExpirar;            // produtos usados que já estão no período de aviso
    private List<IngredienteReceita> ingredientes = new ArrayList<>();
    private List<String> passos = new ArrayList<>();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getImagemUrl() { return imagemUrl; }
    public void setImagemUrl(String imagemUrl) { this.imagemUrl = imagemUrl; }

    public int getTempoPreparacaoMin() { return tempoPreparacaoMin; }
    public void setTempoPreparacaoMin(int tempoPreparacaoMin) { this.tempoPreparacaoMin = tempoPreparacaoMin; }

    public int getPorcoes() { return porcoes; }
    public void setPorcoes(int porcoes) { this.porcoes = porcoes; }

    public int getIngredientesUsados() { return ingredientesUsados; }
    public void setIngredientesUsados(int ingredientesUsados) { this.ingredientesUsados = ingredientesUsados; }

    public int getIngredientesEmFalta() { return ingredientesEmFalta; }
    public void setIngredientesEmFalta(int ingredientesEmFalta) { this.ingredientesEmFalta = ingredientesEmFalta; }

    public int getProdutosAExpirar() { return produtosAExpirar; }
    public void setProdutosAExpirar(int produtosAExpirar) { this.produtosAExpirar = produtosAExpirar; }

    public List<IngredienteReceita> getIngredientes() { return ingredientes; }
    public void setIngredientes(List<IngredienteReceita> ingredientes) { this.ingredientes = ingredientes; }

    public List<String> getPassos() { return passos; }
    public void setPassos(List<String> passos) { this.passos = passos; }

    /**
     * Devolve o menor número de dias para expirar entre todos os ingredientes que existem em casa,
     * ou Integer.MAX_VALUE se nenhum ingrediente tiver validade associada.
     */
    public int menorDiasParaExpirar() {
        int menor = Integer.MAX_VALUE;
        for (IngredienteReceita ingrediente : ingredientes) {
            if (ingrediente.getSituacao() == IngredienteReceita.EM_CASA) {
                if (ingrediente.getDiasParaExpirar() < menor) {
                    menor = ingrediente.getDiasParaExpirar();
                }
            }
        }
        return menor;
    }

    /** Identificadores dos produtos do inventário que esta receita consome (sem repetições). */
    public List<String> idsProdutosUsados() {
        List<String> ids = new ArrayList<>();
        for (IngredienteReceita ingrediente : ingredientes) {
            String idProduto = ingrediente.getIdProduto();
            if (idProduto != null && !ids.contains(idProduto)) {
                ids.add(idProduto);
            }
        }
        return ids;
    }
}
