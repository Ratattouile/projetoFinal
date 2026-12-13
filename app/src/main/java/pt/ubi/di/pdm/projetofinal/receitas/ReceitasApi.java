package pt.ubi.di.pdm.projetofinal.receitas;


import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/**
 * Interface Retrofit da API de receitas (Spoonacular, https://api.spoonacular.com/).
 * O Retrofit gera o código que faz os pedidos HTTP e converte o JSON com o Gson.
 */
public interface ReceitasApi {

    /**
     * Procura receitas a partir dos ingredientes que existem em casa.
     *
     * @param ingredientes   nomes separados por vírgulas (em inglês), por exemplo "milk,egg,tomato"
     * @param numero         número máximo de receitas
     * @param ranking        1 = usar o máximo de ingredientes, 2 = faltar o mínimo de ingredientes
     * @param ignorarBasicos true para ignorar sal, água, óleo, etc.
     */
    @GET("recipes/findByIngredients")
    Call<List<ModelosApiReceitas.ReceitaEncontrada>> procurarPorIngredientes(
            @Query("ingredients") String ingredientes,
            @Query("number") int numero,
            @Query("ranking") int ranking,
            @Query("ignorePantry") boolean ignorarBasicos,
            @Query("apiKey") String chaveApi);

    /** Devolve, num só pedido, o detalhe de várias receitas (tempo, ingredientes e passos). */
    @GET("recipes/informationBulk")
    Call<List<ModelosApiReceitas.ReceitaDetalhe>> obterDetalhes(
            @Query("ids") String ids,
            @Query("apiKey") String chaveApi);
}
