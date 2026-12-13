package pt.ubi.di.pdm.projetofinal.alertas;

/** Um alerta mostrado na lista do ecrã 8: produto que está perto do fim da validade ou já expirou. */
public class Alerta {

    private final String idProduto;
    private final String nomeProduto;
    private final String local;
    private final long diasRestantes;

    public Alerta(String idProduto, String nomeProduto, String local, long diasRestantes) {
        this.idProduto = idProduto;
        this.nomeProduto = nomeProduto;
        this.local = local;
        this.diasRestantes = diasRestantes;
    }

    public String getIdProduto() { return idProduto; }
    public String getNomeProduto() { return nomeProduto; }
    public String getLocal() { return local; }
    public long getDiasRestantes() { return diasRestantes; }
}
