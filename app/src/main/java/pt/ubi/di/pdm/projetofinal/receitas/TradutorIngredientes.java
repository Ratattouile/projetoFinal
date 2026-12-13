package pt.ubi.di.pdm.projetofinal.receitas;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Converte o nome de um produto (em português, por exemplo "Leite UHT meio-gordo Mimosa")
 * no ingrediente, em inglês, que a API de receitas percebe ("milk").
 *
 * A API só aceita ingredientes em inglês e os nomes dos produtos são em português, por isso usamos
 * um pequeno dicionário. Produtos que não estejam no dicionário ficam de fora da pesquisa.
 */
public final class TradutorIngredientes {

    /** português (sem acentos, minúsculas) -> inglês */
    private static final Map<String, String> DICIONARIO = new LinkedHashMap<>();

    /** Entradas do dicionário, das expressões mais longas para as mais curtas. */
    private static final List<Map.Entry<String, String>> ENTRADAS;

    static {
        // adicionar(ingrediente em inglês, palavras ou expressões em português...)
        adicionar("tomato sauce", "molho de tomate", "polpa de tomate");
        adicionar("ground beef", "carne picada");
        adicionar("chicken breast", "peito de frango");
        adicionar("sweet potato", "batata doce");
        adicionar("chickpeas", "grao de bico", "grao");
        adicionar("bell pepper", "pimento", "pimentos");

        adicionar("milk", "leite");
        adicionar("egg", "ovo", "ovos");
        adicionar("butter", "manteiga");
        adicionar("cheese", "queijo");
        adicionar("yogurt", "iogurte", "iogurtes");
        adicionar("cream", "natas");
        adicionar("ham", "fiambre", "presunto");
        adicionar("chicken", "frango");
        adicionar("turkey", "peru");
        adicionar("beef", "vaca", "novilho", "bife");
        adicionar("pork", "porco", "lombo", "entrecosto");
        adicionar("sausage", "salsicha", "salsichas", "chourico", "linguica");
        adicionar("bacon", "bacon", "toucinho");
        adicionar("tuna", "atum", "atum em azeite", "atum ao natural", "atum em oleo");
        adicionar("salmon", "salmao");
        adicionar("cod", "bacalhau");
        adicionar("sardine", "sardinha", "sardinhas", "sardinhas em azeite", "sardinhas em tomate");
        adicionar("shrimp", "camarao", "camaroes", "gamba", "gambas");
        adicionar("rice", "arroz");
        adicionar("spaghetti", "esparguete");
        adicionar("pasta", "massa", "macarrao", "penne", "fusilli");
        adicionar("flour", "farinha");
        adicionar("bread", "pao", "paes");
        adicionar("potato", "batata", "batatas");
        adicionar("onion", "cebola", "cebolas");
        adicionar("garlic", "alho", "alhos");
        adicionar("tomato", "tomate", "tomates");
        adicionar("carrot", "cenoura", "cenouras");
        adicionar("lettuce", "alface");
        adicionar("spinach", "espinafres", "espinafre");
        adicionar("broccoli", "brocolos", "brocolo");
        adicionar("cabbage", "couve", "repolho");
        adicionar("zucchini", "curgete", "curgetes", "courgette");
        adicionar("eggplant", "beringela", "beringelas");
        adicionar("mushroom", "cogumelo", "cogumelos");
        adicionar("pumpkin", "abobora");
        adicionar("peas", "ervilhas", "ervilha");
        adicionar("beans", "feijao", "feijoes");
        adicionar("lentils", "lentilhas");
        adicionar("corn", "milho");
        adicionar("apple", "maca", "macas");
        adicionar("banana", "banana", "bananas");
        adicionar("orange", "laranja", "laranjas");
        adicionar("lemon", "limao", "limoes");
        adicionar("pear", "pera", "peras");
        adicionar("strawberry", "morango", "morangos");
        adicionar("avocado", "abacate");
        adicionar("honey", "mel");
        adicionar("chocolate", "chocolate");

        // Expressões mais longas primeiro, para "batata doce" ganhar a "batata"
        ENTRADAS = new ArrayList<>(DICIONARIO.entrySet());
        ENTRADAS.sort((a, b) -> b.getKey().length() - a.getKey().length());
    }

    private TradutorIngredientes() { }

    private static void adicionar(String ingredienteIngles, String... palavrasPortugues) {
        for (String palavra : palavrasPortugues) {
            DICIONARIO.put(palavra, ingredienteIngles);
        }
    }

    /**
     * Devolve o ingrediente em inglês correspondente ao nome do produto,
     * ou null se o produto não estiver no dicionário.
     */
    public static String traduzir(String nomeProduto) {
        if (nomeProduto == null) {
            return null;
        }
        // Espaços nas pontas para comparar palavras inteiras ("sal" não pode apanhar "salmao")
        String texto = " " + normalizar(nomeProduto) + " ";
        for (Map.Entry<String, String> entrada : ENTRADAS) {
            if (texto.contains(" " + entrada.getKey() + " ")) {
                return entrada.getValue();
            }
        }
        return null;
    }

    /** Minúsculas, sem acentos e só com letras e números separados por um espaço. */
    static String normalizar(String texto) {
        String semAcentos = Normalizer.normalize(texto.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return semAcentos.replaceAll("[^a-z0-9]+", " ").trim();
    }
}
