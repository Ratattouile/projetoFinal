package pt.ubi.di.pdm.projetofinal.modelo;

import com.google.firebase.Timestamp;

public class Produto {
    private String id;
    private String nome;
    private String categoria;
    private String local;
    private int quantidade;
    private Timestamp dataValidade;
    private long diasAviso;
    private Timestamp dataAdicionado;
    private String estado;

    public Produto() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getLocal() { return local; }
    public void setLocal(String local) { this.local = local; }

    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) { this.quantidade = quantidade; }

    public Timestamp getDataValidade() { return dataValidade; }
    public void setDataValidade(Timestamp dataValidade) { this.dataValidade = dataValidade; }

    public long getDiasAviso() { return diasAviso; }
    public void setDiasAviso(long diasAviso) { this.diasAviso = diasAviso; }

    public Timestamp getDataAdicionado() { return dataAdicionado; }
    public void setDataAdicionado(Timestamp dataAdicionado) { this.dataAdicionado = dataAdicionado; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
