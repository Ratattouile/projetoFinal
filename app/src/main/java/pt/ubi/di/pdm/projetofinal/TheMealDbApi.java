package pt.ubi.di.pdm.projetofinal;

import com.google.gson.JsonObject;

import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.GET;
import retrofit2.http.Query;

// API de receitas TheMealDB (gratuita, chave de teste "1")
public interface TheMealDbApi {

    // Receitas que usam um ingrediente (em inglês)
    @GET("api/json/v1/1/filter.php")
    Call<JsonObject> filtrarPorIngrediente(@Query("i") String ingrediente);

    // Detalhe completo de uma receita
    @GET("api/json/v1/1/lookup.php")
    Call<JsonObject> detalhe(@Query("i") String idReceita);

    static TheMealDbApi criar() {
        return new Retrofit.Builder()
                .baseUrl("https://www.themealdb.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(TheMealDbApi.class);
    }
}
