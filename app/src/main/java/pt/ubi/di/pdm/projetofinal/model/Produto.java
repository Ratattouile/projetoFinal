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
}
