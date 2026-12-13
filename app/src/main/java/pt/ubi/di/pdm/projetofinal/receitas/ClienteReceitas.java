package pt.ubi.di.pdm.projetofinal.receitas;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/** Cria (uma só vez) o cliente Retrofit da API de receitas. */
public final class ClienteReceitas {

    private static final String URL_BASE = "https://api.spoonacular.com/";

    private static ReceitasApi api;

    private ClienteReceitas() { }

    public static synchronized ReceitasApi obterApi() {
        if (api == null) {
            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(URL_BASE)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
            api = retrofit.create(ReceitasApi.class);
        }
        return api;
    }
}
