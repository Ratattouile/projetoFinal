package pt.ubi.di.pdm.projetofinal;

import java.util.Locale;

import pt.ubi.di.pdm.projetofinal.model.Produto;

// Ponte entre os nomes portugueses dos produtos e os ingredientes da TheMealDB (em inglês).
// Lista pequena e manual: só cobre os produtos mais comuns.
public final class Ingredientes {

    // Ordem importa: as expressões mais longas primeiro. Lista manual, a cobrir os produtos comuns.
    private static final String[][] MAPA = {
            {"peito de frango", "Chicken Breast"},
            {"coxa de frango", "Chicken Thigh"},
            {"carne picada", "Ground Beef"},
            {"pão de forma", "Bread"},
            {"queijo flamengo", "Cheese"},
            {"queijo fresco", "Cheese"},
            {"queijo ralado", "Parmesan Cheese"},
            {"leite meio-gordo", "Milk"},
            {"leite gordo", "Milk"},
            {"leite magro", "Milk"},
            {"leite de coco", "Coconut Milk"},
            {"iogurte natural", "Yogurt"},
            {"iogurte grego", "Greek Yogurt"},
            {"natas para cozinhar", "Cream"},
            {"massa esparguete", "Spaghetti"},
            {"esparguete", "Spaghetti"},
            {"massa fusilli", "Pasta"},
            {"atum em lata", "Tuna"},
            {"grão de bico", "Chickpeas"},
            {"grão-de-bico", "Chickpeas"},
            {"feijão branco", "White Beans"},
            {"feijão frade", "Black-eyed Peas"},
            {"feijão vermelho", "Kidney Beans"},
            {"óleo de girassol", "Sunflower Oil"},
            {"azeite virgem", "Olive Oil"},
            {"farinha de trigo", "Flour"},
            {"cogumelos", "Mushrooms"},
            {"pimento vermelho", "Red Pepper"},
            {"pimento verde", "Green Pepper"},
            {"couve flor", "Cauliflower"},
            {"couve-flor", "Cauliflower"},
            {"couve lombarda", "Cabbage"},
            {"filetes de peixe", "Fish Fillet"},
            {"bacalhau", "Cod"},
            {"salmão", "Salmon"},
            {"chouriço", "Chorizo"},
            {"presunto", "Ham"},
            {"fiambre fatiado", "Ham"},
            {"fiambre", "Ham"},
            {"mel", "Honey"},
            {"açúcar", "Sugar"},
            {"sal", "Salt"},
            {"azeite", "Olive Oil"},
            {"cenouras", "Carrot"},
            {"cenoura", "Carrot"},
            {"cebolas", "Onion"},
            {"cebola", "Onion"},
            {"alho francês", "Leek"},
            {"alho", "Garlic"},
            {"batatas", "Potato"},
            {"batata", "Potato"},
            {"tomates", "Tomato"},
            {"tomate", "Tomato"},
            {"pepino", "Cucumber"},
            {"courgete", "Zucchini"},
            {"alface", "Lettuce"},
            {"brócolos", "Broccoli"},
            {"brócolo", "Broccoli"},
            {"espinafres", "Spinach"},
            {"espinafre", "Spinach"},
            {"abacate", "Avocado"},
            {"morangos", "Strawberry"},
            {"morango", "Strawberry"},
            {"laranja", "Orange"},
            {"laranjas", "Orange"},
            {"limão", "Lemon"},
            {"pera", "Pear"},
            {"peras", "Pear"},
            {"maçã", "Apple"},
            {"maçãs", "Apple"},
            {"banana", "Banana"},
            {"bananas", "Banana"},
            {"ovos", "Egg"},
            {"ovo", "Egg"},
            {"frango", "Chicken"},
            {"leite", "Milk"},
            {"natas", "Cream"},
            {"queijo", "Cheese"},
            {"iogurte", "Yogurt"},
            {"pão", "Bread"},
            {"manteiga", "Butter"},
            {"arroz", "Rice"},
            {"massa", "Pasta"},
            {"esparguete", "Spaghetti"},
            {"peixe", "Fish"},
            {"carne", "Beef"},
            {"atum", "Tuna"},
            {"feijão", "Beans"},
            {"lentilhas", "Lentils"},
            {"bolacha", "Cookies"},
            {"salsicha", "Sausage"},
            {"ervilhas", "Peas"},
            {"milho", "Corn"},
            {"cogumelo", "Mushroom"},
            {"cenoura ralada", "Carrot"},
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
