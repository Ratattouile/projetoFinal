package pt.ubi.di.pdm.projetofinal.receitas;




import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

/** Testes unitários do critério de prioridade e dos filtros das receitas. */
public class OrdenadorReceitasTest {

    private static Receita criar(String titulo, int usados, int emFalta, int aExpirar, int minutos) {
        Receita receita = new Receita();
        receita.setTitulo(titulo);
        receita.setIngredientesUsados(usados);
        receita.setIngredientesEmFalta(emFalta);
        receita.setProdutosAExpirar(aExpirar);
        receita.setTempoPreparacaoMin(minutos);
        return receita;
    }

    @Test
    public void receitaComMaisProdutosAExpirarVemPrimeiro() {
        Receita poucos = criar("Poucos a expirar", 3, 0, 1, 30);
        Receita muitos = criar("Muitos a expirar", 3, 2, 3, 30);

        List<Receita> resultado = OrdenadorReceitas.ordenarEFiltrar(
                Arrays.asList(poucos, muitos), true, false, false);

        assertEquals("Muitos a expirar", resultado.get(0).getTitulo());
    }

    @Test
    public void aIgualdadeDeProdutosAExpirarVenceQuemTemMenosIngredientesEmFalta() {
        Receita faltaDois = criar("Faltam dois", 2, 2, 2, 30);
        Receita faltaUm = criar("Falta um", 2, 1, 2, 30);

        List<Receita> resultado = OrdenadorReceitas.ordenarEFiltrar(
                Arrays.asList(faltaDois, faltaUm), true, false, false);

        assertEquals("Falta um", resultado.get(0).getTitulo());
    }

    @Test
    public void semPrioridadeDeValidadeOrdenaPorMenosIngredientesEmFalta() {
        Receita muitosAExpirar = criar("Muitos a expirar", 2, 3, 3, 30);
        Receita tenhoQuaseTudo = criar("Quase tudo", 4, 1, 0, 30);

        List<Receita> resultado = OrdenadorReceitas.ordenarEFiltrar(
                Arrays.asList(muitosAExpirar, tenhoQuaseTudo), false, false, false);

        assertEquals("Quase tudo", resultado.get(0).getTitulo());
    }

    @Test
    public void filtroTenhoTudoRemoveReceitasComIngredientesEmFalta() {
        Receita completa = criar("Completa", 3, 0, 1, 30);
        Receita incompleta = criar("Incompleta", 3, 1, 1, 30);

        List<Receita> resultado = OrdenadorReceitas.ordenarEFiltrar(
                Arrays.asList(completa, incompleta), true, true, false);

        assertEquals(1, resultado.size());
        assertEquals("Completa", resultado.get(0).getTitulo());
    }

    @Test
    public void filtroAte20MinRemoveReceitasLentasOuSemTempo() {
        Receita rapida = criar("Rápida", 3, 0, 1, 15);
        Receita lenta = criar("Lenta", 3, 0, 1, 45);
        Receita semTempo = criar("Sem tempo", 3, 0, 1, 0);

        List<Receita> resultado = OrdenadorReceitas.ordenarEFiltrar(
                Arrays.asList(rapida, lenta, semTempo), true, false, true);

        assertEquals(1, resultado.size());
        assertEquals("Rápida", resultado.get(0).getTitulo());
    }
}
