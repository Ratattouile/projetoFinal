package pt.ubi.di.pdm.projetofinal.receitas;

import java.io.Serializable;

/**
 * Um ingrediente de uma receita, já comparado com o inventário.
 * É isto que o detalhe da receita (ecrã 7) mostra: o que existe em casa, com a respetiva validade,
 * o que falta e o que é um ingrediente básico.
 */
public class IngredienteReceita implements Serializable {

    private static final long serialVersionUID = 1L;

    /** O utilizador tem este ingrediente em casa (existe um produto no inventário). */
    public static final int EM_CASA = 0;
    /** O utilizador não tem este ingrediente. */
    public static final int EM_FALTA = 1;
    /** Ingrediente básico (sal, água, óleo, ...), que a pesquisa ignora e não conta como em falta. */
    public static final int BASICO = 2;

    private String nome;              // nome do ingrediente (em inglês, vem da API)
    private String texto;             // linha original da receita, por exemplo "2 cups milk"
    private int situacao;             // EM_CASA, EM_FALTA ou BASICO
    private String idProduto;         // produto do inventário usado (só se EM_CASA e encontrado)
    private String nomeProduto;       // nome desse produto
    private int diasParaExpirar;      // dias até à validade desse produto

    public IngredienteReceita(String nome, String texto, int situacao,
                              String idProduto, String nomeProduto, int diasParaExpirar) {
        this.nome = nome;
        this.texto = texto;
        this.situacao = situacao;
        this.idProduto = idProduto;
        this.nomeProduto = nomeProduto;
        this.diasParaExpirar = diasParaExpirar;
    }

    public String getNome() { return nome; }
    public String getTexto() { return texto; }
    public int getSituacao() { return situacao; }
    public String getIdProduto() { return idProduto; }
    public String getNomeProduto() { return nomeProduto; }
    public int getDiasParaExpirar() { return diasParaExpirar; }
}
