package pt.ubi.di.pdm.projetofinal.model;

import java.util.ArrayList;
import java.util.List;

// Uma sugestão de receita, com os produtos do inventário que usa
public class Receita {
    public final String id;
    public final String nome;
    public final String imagem;
    public final List<String> produtosUsados = new ArrayList<>();
    public long diasMinimos = Long.MAX_VALUE;   // validade do produto que expira primeiro

    public Receita(String id, String nome, String imagem) {
        this.id = id;
        this.nome = nome;
        this.imagem = imagem;
    }
}
