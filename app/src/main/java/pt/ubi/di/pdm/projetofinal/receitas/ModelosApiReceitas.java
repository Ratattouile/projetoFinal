package pt.ubi.di.pdm.projetofinal.receitas;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Classes que espelham o JSON devolvido pela API de receitas (Spoonacular).
 * São só contentores de dados para o Gson preencher, por isso os campos são públicos.
 * O nome entre aspas em @SerializedName é o nome do campo no JSON.
 */
public final class ModelosApiReceitas {

    private ModelosApiReceitas() { }

    /** Elemento da resposta de GET /recipes/findByIngredients. */
    public static class ReceitaEncontrada {
        @SerializedName("id") public int id;
        @SerializedName("title") public String titulo;
        @SerializedName("image") public String imagem;
        @SerializedName("usedIngredientCount") public int ingredientesUsados;
        @SerializedName("missedIngredientCount") public int ingredientesEmFalta;
        @SerializedName("usedIngredients") public List<IngredienteApi> usados;
        @SerializedName("missedIngredients") public List<IngredienteApi> emFalta;
    }

    /** Ingrediente (nas listas de usados, em falta e no detalhe da receita). */
    public static class IngredienteApi {
        @SerializedName("id") public int id;
        @SerializedName("name") public String nome;
        @SerializedName("original") public String original;
    }

    /** Elemento da resposta de GET /recipes/informationBulk. */
    public static class ReceitaDetalhe {
        @SerializedName("id") public int id;
        @SerializedName("title") public String titulo;
        @SerializedName("image") public String imagem;
        @SerializedName("readyInMinutes") public int minutos;
        @SerializedName("servings") public int porcoes;
        @SerializedName("extendedIngredients") public List<IngredienteApi> ingredientes;
        @SerializedName("analyzedInstructions") public List<Instrucoes> instrucoes;
        @SerializedName("instructions") public String instrucoesTexto;   // texto simples ou HTML
    }

    public static class Instrucoes {
        @SerializedName("steps") public List<Passo> passos;
    }

    public static class Passo {
        @SerializedName("number") public int numero;
        @SerializedName("step") public String texto;
    }
}
