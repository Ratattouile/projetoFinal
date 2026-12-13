package pt.ubi.di.pdm.projetofinal.receitas;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Ordena e filtra as receitas do ecrã 6. Não depende do Android, por isso tem testes unitários.
 *
 * Critério de prioridade ("A expirar primeiro"):
 *  1. primeiro as receitas que usam mais produtos perto do fim da validade;
 *  2. depois as que precisam de menos ingredientes em falta;
 *  3. por fim, as que usam mais ingredientes que existem em casa.
 */
public final class OrdenadorReceitas {

    public static final int LIMITE_RAPIDA_MIN = 20;

    /** Critério de prioridade ("A expirar primeiro"): menor días para expirar primeiro. */
    public static final Comparator<Receita> PRIORIDADE = (a, b) -> {
        int comparacao = Integer.compare(a.menorDiasParaExpirar(), b.menorDiasParaExpirar());
        if (comparacao != 0) {
            return comparacao;
        }
        comparacao = Integer.compare(b.getProdutosAExpirar(), a.getProdutosAExpirar());
        if (comparacao != 0) {
            return comparacao;
        }
        comparacao = Integer.compare(a.getIngredientesEmFalta(), b.getIngredientesEmFalta());
        if (comparacao != 0) {
            return comparacao;
        }
        return Integer.compare(b.getIngredientesUsados(), a.getIngredientesUsados());
    };

    /** Critério usado quando "A expirar primeiro" está desligado: menos ingredientes em falta primeiro. */
    private static final Comparator<Receita> MENOS_EM_FALTA = (a, b) -> {
        int comparacao = Integer.compare(a.getIngredientesEmFalta(), b.getIngredientesEmFalta());
        if (comparacao != 0) {
            return comparacao;
        }
        return Integer.compare(b.getIngredientesUsados(), a.getIngredientesUsados());
    };

    private OrdenadorReceitas() { }

    /**
     * Aplica os filtros escolhidos e devolve uma lista nova, já ordenada.
     *
     * @param aExpirarPrimeiro ordena pela prioridade de validade
     * @param tenhoTudo        só receitas sem ingredientes em falta
     * @param ate20Min         só receitas com tempo de preparação conhecido e até 20 minutos
     */
    public static List<Receita> ordenarEFiltrar(List<Receita> receitas, boolean aExpirarPrimeiro,
                                                boolean tenhoTudo, boolean ate20Min) {
        List<Receita> resultado = new ArrayList<>();
        for (Receita receita : receitas) {
            if (tenhoTudo && receita.getIngredientesEmFalta() > 0) {
                continue;
            }
            int minutos = receita.getTempoPreparacaoMin();
            if (ate20Min && (minutos <= 0 || minutos > LIMITE_RAPIDA_MIN)) {
                continue;
            }
            resultado.add(receita);
        }
        Collections.sort(resultado, aExpirarPrimeiro ? PRIORIDADE : MENOS_EM_FALTA);
        return resultado;
    }
}
