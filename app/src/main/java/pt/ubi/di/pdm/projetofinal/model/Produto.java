package pt.ubi.di.pdm.projetofinal.model;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.Exclude;

// Modelo de dados do Firestore: users/{uid}/produtos/{idProduto}
public class Produto {

    public static final String LOCAL_FRIGORIFICO = "FRIGORIFICO";
    public static final String LOCAL_DESPENSA = "DESPENSA";

    public static final String ESTADO_ATIVO = "ATIVO";
    public static final String ESTADO_CONSUMIDO = "CONSUMIDO";
    public static final String ESTADO_DESPERDICADO = "DESPERDICADO";

    @Exclude
    public String id;            // id do documento no Firestore (não é guardado como campo)
    public String nome;
    public String codigoBarras;
    public String categoria;
    public String local;         // FRIGORIFICO ou DESPENSA
    public long quantidade;
    public Timestamp dataValidade;
    public long diasAviso;
    public Timestamp dataAdicionado;
    public String estado = ESTADO_ATIVO;

    // Construtor vazio exigido pelo Firestore
    public Produto() {
    }

    public Produto(String nome, String codigoBarras, String categoria, String local,
                   long quantidade, Timestamp dataValidade, long diasAviso) {
        this.nome = nome;
        this.codigoBarras = codigoBarras;
        this.categoria = categoria;
        this.local = local;
        this.quantidade = quantidade;
        this.dataValidade = dataValidade;
        this.diasAviso = diasAviso;
        this.dataAdicionado = Timestamp.now();
        this.estado = ESTADO_ATIVO;
    }

    // Dias até à validade: 0 = hoje, negativo = já expirou
    public long diasAte() {
        if (dataValidade == null) return Long.MAX_VALUE;
        long ms = dataValidade.toDate().getTime() - System.currentTimeMillis();
        return Math.floorDiv(ms, 86_400_000L);
    }

    // Está dentro do aviso (ou já expirou)
    public boolean aExpirar() {
        return diasAte() <= diasAviso;
    }

    // ---- Getters e setters (usados pelo código do Elemento 3) ----

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getCodigoBarras() { return codigoBarras; }
    public void setCodigoBarras(String codigoBarras) { this.codigoBarras = codigoBarras; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getLocal() { return local; }
    public void setLocal(String local) { this.local = local; }

    public int getQuantidade() { return (int) quantidade; }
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
