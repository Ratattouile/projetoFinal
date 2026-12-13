package pt.ubi.di.pdm.projetofinal;

import java.util.Locale;

import pt.ubi.di.pdm.projetofinal.model.Produto;

// Ponte entre os nomes portugueses dos produtos e os ingredientes da TheMealDB (em inglês).
// Lista pequena e manual: só cobre os produtos mais comuns.
public final class Ingredientes {

    // Ordem importa: as expressões mais longas primeiro
    private static final String[][] MAPA = {
            {"peito de frango", "Chicken Breast"},
            {"frango", "Chicken"},
            {"ovos", "Egg"}, {"ovo", "Egg"},
            {"leite", "Milk"},
            {"queijo", "Cheese"},
            {"iogurte", "Yogurt"},
            {"fiambre", "Ham"},
            {"pão", "Bread"},
            {"cenouras", "Carrot"}, {"cenoura", "Carrot"},
            {"manteiga", "Butter"},
            {"arroz", "Rice"},
            {"massa", "Pasta"},
            {"tomate", "Tomato"}, {"tomates", "Tomato"},
            {"batata", "Potato"}, {"batatas", "Potato"},
            {"cebola", "Onion"}, {"cebolas", "Onion"},
            {"alho", "Garlic"},
            {"peixe", "Fish"},
            {"carne", "Beef"},
            {"atum", "Tuna"},
            {"feijão", "Beans"},
            {"maçã", "Apple"},
            {"banana", "Banana"},
            {"limão", "Lemon"},
            {"espinafres", "Spinach"}, {"espinafre", "Spinach"}
    };

    private Ingredientes() {
    }

    // Nome do produto em inglês para a TheMealDB, ou null se não estiver na lista
    public static String traduzir(String nomeProduto) {
        if (nomeProduto == null) return null;
        String base = nomeProduto.split(" · ")[0].trim().toLowerCase(Locale.ROOT);
        for (String[] par : MAPA) {
            if (base.equals(par[0]) || base.startsWith(par[0] + " ") || base.endsWith(" " + par[0])) {
                return par[1];
            }
        }
        return null;
    }

    // Um produto corresponde a um ingrediente em inglês (ex.: "Chicken Breast" ~ "Chicken")
    public static boolean corresponde(Produto p, String ingredienteEn) {
        String en = traduzir(p.nome);
        if (en == null || ingredienteEn == null) return false;
        return ingredienteEn.toLowerCase(Locale.ROOT).contains(en.toLowerCase(Locale.ROOT));
    }
}
