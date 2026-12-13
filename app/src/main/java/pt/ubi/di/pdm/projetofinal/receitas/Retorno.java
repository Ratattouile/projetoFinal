package pt.ubi.di.pdm.projetofinal.receitas;

/**
 * Resposta de uma operação assíncrona (pedidos à API de receitas).
 * Os métodos são sempre chamados na thread principal, por isso podem mexer no ecrã.
 */
public interface Retorno<T> {

    void aoSucesso(T resultado);

    /** A mensagem já está escrita em português e pronta a mostrar ao utilizador. */
    void aoErro(String mensagem);
}