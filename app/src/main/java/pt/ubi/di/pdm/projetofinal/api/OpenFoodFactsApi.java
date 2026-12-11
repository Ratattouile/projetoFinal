package pt.ubi.di.pdm.projetofinal.api;

import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.GET;
import retrofit2.http.Headers;
import retrofit2.http.Path;

public interface OpenFoodFactsApi {

    // A Open Food Facts pede que cada app se identifique
    @Headers("User-Agent: AntiDesperdicio/1.0 (projeto academico UBI)")
    @GET("api/v2/product/{codigo}.json?fields=product_name,product_name_pt,brands,categories_tags,image_front_small_url")
    Call<ProdutoApiResposta> obterProduto(@Path("codigo") String codigo);

    // Cria a ligação à API
    static OpenFoodFactsApi criar() {
        return new Retrofit.Builder()
                .baseUrl("https://world.openfoodfacts.org/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(OpenFoodFactsApi.class);
    }
}