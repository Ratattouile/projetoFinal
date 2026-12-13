package pt.ubi.di.pdm.projetofinal.receitas;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import pt.ubi.di.pdm.projetofinal.BuildConfig;
import pt.ubi.di.pdm.projetofinal.alertas.RegrasAlerta;
import pt.ubi.di.pdm.projetofinal.model.Produto;
import pt.ubi.di.pdm.projetofinal.receitas.ModelosApiReceitas.IngredienteApi;
import pt.ubi.di.pdm.projetofinal.receitas.ModelosApiReceitas.Instrucoes;
import pt.ubi.di.pdm.projetofinal.receitas.ModelosApiReceitas.Passo;
import pt.ubi.di.pdm.projetofinal.receitas.ModelosApiReceitas.ReceitaDetalhe;
import pt.ubi.di.pdm.projetofinal.receitas.ModelosApiReceitas.ReceitaEncontrada;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReceitaRepository {

    private static final String ETIQUETA = "ReceitaRepository";

    private static final int NUMERO_MAXIMO_RECEITAS = 10;
    private static final int MAXIMO_INGREDIENTES_NA_PESQUISA = 10;
    private static final int RANKING_MAXIMIZAR_USADOS = 1;
    private static final long VALIDADE_CACHE_MS = 24L * 60L * 60L * 1000L;

    private static final String FICHEIRO_CACHE = "cache_receitas";
    private static final String CHAVE_CACHE_PESQUISA = "pesquisa";
    private static final String CHAVE_CACHE_MOMENTO = "momento";
    private static final String CHAVE_CACHE_JSON = "json";

    private final SharedPreferences cache;
    private final Gson gson = new Gson();

    public ReceitaRepository(Context contexto) {
        this.cache = contexto.getApplicationContext()
                .getSharedPreferences(FICHEIRO_CACHE, Context.MODE_PRIVATE);
    }

    public void obterReceitaSugerida(List<Produto> produtos, final Retorno<Receita> retorno) {
        procurarReceitas(produtos, new Retorno<List<Receita>>() {
            @Override
            public void aoSucesso(List<Receita> receitas) {
                List<Receita> ordenadas = OrdenadorReceitas.ordenarEFiltrar(receitas, true, false, false);
                retorno.aoSucesso(ordenadas.isEmpty() ? null : ordenadas.get(0));
            }

            @Override
            public void aoErro(String mensagem) {
                retorno.aoErro(mensagem);
            }
        });
    }

    public void procurarReceitas(List<Produto> produtos, final Retorno<List<Receita>> retorno) {
        final LocalDate hoje = LocalDate.now();

        List<Produto> utilizaveis = new ArrayList<>();
        for (Produto produto : produtos) {
            if (RegrasAlerta.estaAtivo(produto) && RegrasAlerta.diasRestantes(produto, hoje) >= 0) {
                utilizaveis.add(produto);
            }
        }
        Collections.sort(utilizaveis, (a, b) -> Long.compare(
                RegrasAlerta.diasRestantes(a, hoje), RegrasAlerta.diasRestantes(b, hoje)));

        final Map<String, List<Produto>> produtosPorIngrediente = new LinkedHashMap<>();
        for (Produto produto : utilizaveis) {
            String ingrediente = TradutorIngredientes.traduzir(produto.getNome());
            if (ingrediente == null) {
                continue;
            }
            if (!produtosPorIngrediente.containsKey(ingrediente)) {
                if (produtosPorIngrediente.size() >= MAXIMO_INGREDIENTES_NA_PESQUISA) {
                    continue;
                }
                produtosPorIngrediente.put(ingrediente, new ArrayList<Produto>());
            }
            produtosPorIngrediente.get(ingrediente).add(produto);
        }
        
        final String pesquisa = produtosPorIngrediente.isEmpty() ? "default" : String.join(",", produtosPorIngrediente.keySet());

        List<Receita> emCache = lerCache(pesquisa);
        if (emCache != null && !emCache.isEmpty()) {
            retorno.aoSucesso(emCache);
            return;
        }

        final String chave = BuildConfig.SPOONACULAR_API_KEY;
        if (chave == null || chave.trim().isEmpty()) {
            List<Receita> exemplos = obterReceitasExemplo(utilizaveis);
                        retorno.aoSucesso(exemplos);
            return;
        }

        ClienteReceitas.obterApi()
                .procurarPorIngredientes(pesquisa, NUMERO_MAXIMO_RECEITAS, RANKING_MAXIMIZAR_USADOS, true, chave)
                .enqueue(new Callback<List<ReceitaEncontrada>>() {
                    @Override
                    public void onResponse(Call<List<ReceitaEncontrada>> chamada, Response<List<ReceitaEncontrada>> resposta) {
                        if (resposta.isSuccessful() && resposta.body() != null && !resposta.body().isEmpty()) {
                            obterDetalhes(resposta.body(), produtosPorIngrediente, hoje, pesquisa, chave, retorno);
                        } else {
                            devolverCacheOuErro(retorno);
                        }
                    }

                    @Override
                    public void onFailure(Call<List<ReceitaEncontrada>> chamada, Throwable erro) {
                        devolverCacheOuErro(retorno);
                    }
                });
    }

    private void obterDetalhes(final List<ReceitaEncontrada> encontradas,
                               final Map<String, List<Produto>> produtosPorIngrediente,
                               final LocalDate hoje, final String pesquisa, String chave,
                               final Retorno<List<Receita>> retorno) {
        List<String> ids = new ArrayList<>();
        for (ReceitaEncontrada encontrada : encontradas) {
            ids.add(String.valueOf(encontrada.id));
        }

        ClienteReceitas.obterApi()
                .obterDetalhes(String.join(",", ids), chave)
                .enqueue(new Callback<List<ReceitaDetalhe>>() {
                    @Override
                    public void onResponse(Call<List<ReceitaDetalhe>> chamada, Response<List<ReceitaDetalhe>> resposta) {
                        List<ReceitaDetalhe> detalhes = resposta.isSuccessful() ? resposta.body() : null;
                        List<Receita> receitas = construirReceitas(encontradas, detalhes, produtosPorIngrediente, hoje);
                        if (detalhes != null) {
                            guardarCache(pesquisa, receitas);
                        }
                        retorno.aoSucesso(receitas);
                    }

                    @Override
                    public void onFailure(Call<List<ReceitaDetalhe>> chamada, Throwable erro) {
                        List<Receita> receitas = construirReceitas(encontradas, null, produtosPorIngrediente, hoje);
                        retorno.aoSucesso(receitas);
                    }
                });
    }

    private List<Receita> construirReceitas(List<ReceitaEncontrada> encontradas,
                                            List<ReceitaDetalhe> detalhes,
                                            Map<String, List<Produto>> produtosPorIngrediente,
                                            LocalDate hoje) {
        List<Receita> receitas = new ArrayList<>();
        for (ReceitaEncontrada encontrada : encontradas) {
            ReceitaDetalhe detalhe = procurarDetalhe(detalhes, encontrada.id);
            receitas.add(construirReceita(encontrada, detalhe, produtosPorIngrediente, hoje));
        }
        return receitas;
    }

    private static ReceitaDetalhe procurarDetalhe(List<ReceitaDetalhe> detalhes, int id) {
        if (detalhes != null) {
            for (ReceitaDetalhe detalhe : detalhes) {
                if (detalhe.id == id) {
                    return detalhe;
                }
            }
        }
        return null;
    }

    private static Receita construirReceita(ReceitaEncontrada encontrada, ReceitaDetalhe detalhe,
                                            Map<String, List<Produto>> produtosPorIngrediente,
                                            LocalDate hoje) {
        Receita receita = new Receita();
        receita.setId(encontrada.id);
        receita.setTitulo(encontrada.titulo);
        receita.setImagemUrl(detalhe != null && detalhe.imagem != null ? detalhe.imagem : encontrada.imagem);
        receita.setIngredientesUsados(encontrada.ingredientesUsados);
        receita.setIngredientesEmFalta(encontrada.ingredientesEmFalta);
        if (detalhe != null) {
            receita.setTempoPreparacaoMin(detalhe.minutos);
            receita.setPorcoes(detalhe.porcoes);
        }

        List<IngredienteApi> todos = new ArrayList<>();
        if (detalhe != null && detalhe.ingredientes != null) {
            todos.addAll(detalhe.ingredientes);
        }
        if (todos.isEmpty()) {
            if (encontrada.usados != null) {
                todos.addAll(encontrada.usados);
            }
            if (encontrada.emFalta != null) {
                todos.addAll(encontrada.emFalta);
            }
        }

        List<IngredienteReceita> ingredientes = new ArrayList<>();
        Set<String> produtosJaAssociados = new HashSet<>();
        int produtosAExpirar = 0;

        for (IngredienteApi ingrediente : todos) {
            String nome = ingrediente.nome == null ? "" : ingrediente.nome.toLowerCase(Locale.ROOT);
            String texto = ingrediente.original != null ? ingrediente.original : nome;

            if (contem(encontrada.usados, ingrediente)) {
                Produto produto = procurarProduto(nome, produtosPorIngrediente, produtosJaAssociados);
                if (produto != null) {
                    produtosJaAssociados.add(produto.getId());
                    if (RegrasAlerta.deveAlertar(produto, hoje)) {
                        produtosAExpirar++;
                    }
                    int dias = (int) RegrasAlerta.diasRestantes(produto, hoje);
                    ingredientes.add(new IngredienteReceita(nome, texto, IngredienteReceita.EM_CASA,
                            produto.getId(), produto.getNome(), dias));
                } else {
                    // Sem produto correspondente no inventário, não se marca como "em casa"
                    ingredientes.add(new IngredienteReceita(nome, texto, IngredienteReceita.BASICO,
                            null, null, 0));
                }
            } else if (contem(encontrada.emFalta, ingrediente)) {
                ingredientes.add(new IngredienteReceita(nome, texto, IngredienteReceita.EM_FALTA,
                        null, null, 0));
            } else {
                ingredientes.add(new IngredienteReceita(nome, texto, IngredienteReceita.BASICO,
                        null, null, 0));
            }
        }
        receita.setIngredientes(ingredientes);
        receita.setProdutosAExpirar(produtosAExpirar);
        receita.setPassos(extrairPassos(detalhe));
        return receita;
    }

    private static boolean contem(List<IngredienteApi> lista, IngredienteApi ingrediente) {
        if (lista == null) {
            return false;
        }
        for (IngredienteApi outro : lista) {
            boolean mesmoId = ingrediente.id > 0 && outro.id == ingrediente.id;
            boolean mesmoNome = outro.nome != null && outro.nome.equalsIgnoreCase(ingrediente.nome);
            if (mesmoId || mesmoNome) {
                return true;
            }
        }
        return false;
    }

    private static Produto procurarProduto(String nomeIngrediente,
                                           Map<String, List<Produto>> produtosPorIngrediente,
                                           Set<String> produtosJaAssociados) {
        for (Map.Entry<String, List<Produto>> entrada : produtosPorIngrediente.entrySet()) {
            // Palavra inteira (com plural): "egg" apanha "eggs", mas não "eggplant"
            String frase = " " + nomeIngrediente + " ";
            String chave = entrada.getKey();
            if (frase.contains(" " + chave + " ") || frase.contains(" " + chave + "s ")
                    || frase.contains(" " + chave + "es ")) {
                for (Produto produto : entrada.getValue()) {
                    if (!produtosJaAssociados.contains(produto.getId())) {
                        return produto;
                    }
                }
            }
        }
        return null;
    }

    private static List<String> extrairPassos(ReceitaDetalhe detalhe) {
        List<String> passos = new ArrayList<>();
        if (detalhe == null) {
            return passos;
        }
        if (detalhe.instrucoes != null) {
            for (Instrucoes bloco : detalhe.instrucoes) {
                if (bloco.passos == null) {
                    continue;
                }
                for (Passo passo : bloco.passos) {
                    if (passo.texto != null && !passo.texto.trim().isEmpty()) {
                        passos.add(passo.texto.trim());
                    }
                }
            }
        }
        if (passos.isEmpty() && detalhe.instrucoesTexto != null) {
            for (String linha : detalhe.instrucoesTexto.replaceAll("<[^>]*>", "\n").split("\n")) {
                if (!linha.trim().isEmpty()) {
                    passos.add(linha.trim());
                }
            }
        }
        return passos;
    }

    public static List<Receita> obterReceitasExemplo(List<Produto> produtos) {
        List<Receita> receitas = new ArrayList<>();

        Receita r1 = new Receita();
        r1.setId(101);
        r1.setTitulo("Omelete de fiambre e queijo");
        r1.setTempoPreparacaoMin(15);
        r1.setPorcoes(2);
        r1.setProdutosAExpirar(2);
        r1.setIngredientesUsados(5);
        r1.setIngredientesEmFalta(0);
        r1.setImagemUrl("https://spoonacular.com/recipeImages/653670-312x231.jpg");
        List<IngredienteReceita> ing1 = new ArrayList<>();
        ing1.add(new IngredienteReceita("fiambre", "Fiambre fatiado", IngredienteReceita.EM_CASA, "p1", "Fiambre fatiado", 1));
        ing1.add(new IngredienteReceita("queijo", "Queijo flamengo", IngredienteReceita.EM_CASA, "p2", "Queijo flamengo", 4));
        ing1.add(new IngredienteReceita("ovos", "Ovos (3)", IngredienteReceita.EM_CASA, "p3", "Ovos", 14));
        ing1.add(new IngredienteReceita("manteiga", "Manteiga", IngredienteReceita.EM_CASA, "p4", "Manteiga", 50));
        ing1.add(new IngredienteReceita("sal", "Sal e pimenta", IngredienteReceita.BASICO, null, null, 0));
        r1.setIngredientes(ing1);
        List<String> passos1 = new ArrayList<>();
        passos1.add("Bater os ovos com sal e pimenta.");
        passos1.add("Juntar o fiambre e o queijo cortados.");
        passos1.add("Cozinhar em lume médio 3–4 min de cada lado.");
        r1.setPassos(passos1);
        receitas.add(r1);

        Receita r2 = new Receita();
        r2.setId(102);
        r2.setTitulo("Smoothie de iogurte e banana");
        r2.setTempoPreparacaoMin(5);
        r2.setPorcoes(1);
        r2.setProdutosAExpirar(1);
        r2.setIngredientesUsados(3);
        r2.setIngredientesEmFalta(1);
        r2.setImagemUrl("https://spoonacular.com/recipeImages/660266-312x231.jpg");
        List<IngredienteReceita> ing2 = new ArrayList<>();
        ing2.add(new IngredienteReceita("iogurte", "Iogurte natural", IngredienteReceita.EM_CASA, "p5", "Iogurte natural", 0));
        ing2.add(new IngredienteReceita("banana", "Banana", IngredienteReceita.EM_CASA, null, null, 2));
        ing2.add(new IngredienteReceita("leite", "Leite", IngredienteReceita.EM_CASA, null, null, 3));
        ing2.add(new IngredienteReceita("mel", "Mel", IngredienteReceita.EM_FALTA, null, null, 0));
        r2.setIngredientes(ing2);
        List<String> passos2 = new ArrayList<>();
        passos2.add("Colocar todos os ingredientes no liquidificador.");
        passos2.add("Triturar até obter uma mistura homogénea e servir.");
        r2.setPassos(passos2);
        receitas.add(r2);

        Receita r3 = new Receita();
        r3.setId(103);
        r3.setTitulo("Tostas de pão com atum");
        r3.setTempoPreparacaoMin(10);
        r3.setPorcoes(2);
        r3.setProdutosAExpirar(1);
        r3.setIngredientesUsados(4);
        r3.setIngredientesEmFalta(0);
        r3.setImagemUrl("https://spoonacular.com/recipeImages/663845-312x231.jpg");
        List<IngredienteReceita> ing3 = new ArrayList<>();
        ing3.add(new IngredienteReceita("pao", "Pão de forma", IngredienteReceita.EM_CASA, "p6", "Pão de forma", 3));
        ing3.add(new IngredienteReceita("atum", "Atum em conserva", IngredienteReceita.EM_CASA, null, null, 10));
        ing3.add(new IngredienteReceita("maionese", "Maionese", IngredienteReceita.EM_CASA, null, null, 20));
        ing3.add(new IngredienteReceita("orégãos", "Orégãos", IngredienteReceita.BASICO, null, null, 0));
        r3.setIngredientes(ing3);
        List<String> passos3 = new ArrayList<>();
        passos3.add("Misturar o atum com a maionese e orégãos.");
        passos3.add("Rechear as fatias de pão e tostar durante 5 minutos.");
        r3.setPassos(passos3);
        receitas.add(r3);

        Receita r4 = new Receita();
        r4.setId(104);
        r4.setTitulo("Frango com arroz e cenoura");
        r4.setTempoPreparacaoMin(35);
        r4.setPorcoes(4);
        r4.setProdutosAExpirar(2);
        r4.setIngredientesUsados(6);
        r4.setIngredientesEmFalta(1);
        r4.setImagemUrl("https://spoonacular.com/recipeImages/640822-312x231.jpg");
        List<IngredienteReceita> ing4 = new ArrayList<>();
        ing4.add(new IngredienteReceita("frango", "Peito de frango", IngredienteReceita.EM_CASA, "p7", "Peito de frango", 5));
        ing4.add(new IngredienteReceita("cenoura", "Cenouras", IngredienteReceita.EM_CASA, "p8", "Cenouras", 8));
        ing4.add(new IngredienteReceita("arroz", "Arroz carolino", IngredienteReceita.EM_CASA, null, null, 30));
        ing4.add(new IngredienteReceita("cebola", "Cebola e alho", IngredienteReceita.EM_CASA, null, null, 15));
        ing4.add(new IngredienteReceita("azeite", "Azeite e sal", IngredienteReceita.BASICO, null, null, 0));
        ing4.add(new IngredienteReceita("salsa", "Salsa fresca", IngredienteReceita.EM_FALTA, null, null, 0));
        r4.setIngredientes(ing4);
        List<String> passos4 = new ArrayList<>();
        passos4.add("Refogar a cebola, alho e cenoura em azeite.");
        passos4.add("Juntar o frango aos cubos e deixar dourar.");
        passos4.add("Adicionar o arroz e a água, cozinhando em lume brando durante 20 minutos.");
        r4.setPassos(passos4);
        receitas.add(r4);

        return receitas;
    }

    private List<Receita> lerCache(String pesquisa) {
        if (!pesquisa.equals(cache.getString(CHAVE_CACHE_PESQUISA, null))) {
            return null;
        }
        long idade = System.currentTimeMillis() - cache.getLong(CHAVE_CACHE_MOMENTO, 0L);
        String json = cache.getString(CHAVE_CACHE_JSON, null);
        if (json == null || idade > VALIDADE_CACHE_MS) {
            return null;
        }
        try {
            Type tipo = new TypeToken<List<Receita>>() { }.getType();
            return gson.fromJson(json, tipo);
        } catch (JsonSyntaxException erro) {
            return null;
        }
    }

    // Se a API falhar (ex.: quota esgotada), mostra as últimas receitas reais guardadas
    private void devolverCacheOuErro(Retorno<List<Receita>> retorno) {
        String json = cache.getString(CHAVE_CACHE_JSON, null);
        if (json != null) {
            try {
                Type tipo = new TypeToken<List<Receita>>() { }.getType();
                List<Receita> guardadas = gson.fromJson(json, tipo);
                if (guardadas != null && !guardadas.isEmpty()) {
                    retorno.aoSucesso(guardadas);
                    return;
                }
            } catch (JsonSyntaxException erro) {
                // cache inválida: segue para o erro
            }
        }
        retorno.aoErro("Não foi possível obter receitas. Verifica a ligação ou tenta mais tarde.");
    }

    private void guardarCache(String pesquisa, List<Receita> receitas) {
        cache.edit()
                .putString(CHAVE_CACHE_PESQUISA, pesquisa)
                .putLong(CHAVE_CACHE_MOMENTO, System.currentTimeMillis())
                .putString(CHAVE_CACHE_JSON, gson.toJson(receitas))
                .apply();
    }
}
