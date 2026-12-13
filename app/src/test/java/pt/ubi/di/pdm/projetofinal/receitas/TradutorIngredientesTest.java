package pt.ubi.di.pdm.projetofinal.receitas;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

/** Testes unitários da tradução dos nomes dos produtos para ingredientes em inglês. */
public class TradutorIngredientesTest {

    @Test
    public void traduzNomesComunsDeProdutos() {
        assertEquals("milk", TradutorIngredientes.traduzir("Leite UHT meio-gordo"));
        assertEquals("egg", TradutorIngredientes.traduzir("Ovos classe M"));
        assertEquals("cheese", TradutorIngredientes.traduzir("Queijo flamengo fatiado"));
        assertEquals("tuna", TradutorIngredientes.traduzir("Atum em azeite"));
    }

    @Test
    public void expressoesMaisLongasTemPrioridade() {
        assertEquals("sweet potato", TradutorIngredientes.traduzir("Batata-doce"));
        assertEquals("potato", TradutorIngredientes.traduzir("Batata"));
        assertEquals("chicken breast", TradutorIngredientes.traduzir("Peito de frango"));
        assertEquals("tomato sauce", TradutorIngredientes.traduzir("Molho de tomate"));
    }

    @Test
    public void ignoraAcentosEMaiusculas() {
        assertEquals("salmon", TradutorIngredientes.traduzir("SALMÃO fumado"));
        assertEquals("bread", TradutorIngredientes.traduzir("Pão de forma"));
    }

    @Test
    public void devolveNuloParaProdutosDesconhecidos() {
        assertNull(TradutorIngredientes.traduzir("Detergente"));
        assertNull(TradutorIngredientes.traduzir(null));
    }

    @Test
    public void soComparaPalavrasInteiras() {
        // "mel" aparece dentro de "marmelada", mas não é a palavra "mel"
        assertNull(TradutorIngredientes.traduzir("Marmelada"));
    }
}
