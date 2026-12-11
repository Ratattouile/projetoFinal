package pt.ubi.di.pdm.projetofinal.api;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ProdutoApiResposta {
    public int status;            // 1 = encontrado, 0 = não existe
    public Produto product;

    public static class Produto {
        @SerializedName("product_name")    public String nome;
        @SerializedName("product_name_pt") public String nomePt;
        @SerializedName("brands")          public String marca;
        @SerializedName("categories_tags") public List<String> categorias;
        @SerializedName("image_front_small_url") public String imagem;
    }
}