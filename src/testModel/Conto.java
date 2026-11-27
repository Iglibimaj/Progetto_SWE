package testModel;

public class Conto {
    private float saldo;
    private final String cognome;
    private final String nome;
    private final String iban;
    private final String filiale;
    private final int idConto;

    public Conto(float saldo, String nome, String cognome, String iban, String filiale,
                 int idConto) {
        this.saldo = saldo;
        this.cognome = cognome;
        this.nome = nome;
        this.iban = iban;
        this.filiale = filiale;
        this.idConto = idConto;
    }

    public float getSaldo() {
        return saldo;
    }

    public String getNome() {
        return nome;
    }

    public String getCognome() {
        return cognome;
    }

    public String getIBAN() {
        return iban;
    }

    public String getFiliale() {
        return filiale;
    }

    public int getIdConto() {
        return idConto;
    }

    public void aggiornaSaldo(float saldo) {
        if (!Float.isFinite(saldo) || saldo < 0) {
            throw new IllegalArgumentException("Il saldo deve essere finito e non negativo.");
        }
        this.saldo = saldo;
    }
}
