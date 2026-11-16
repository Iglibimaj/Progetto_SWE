package Model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Conto {
    private float saldo;
    private String Cognome;
    private String Nome;
    private final String IBAN;
    private final String filiale;

    public Conto(float saldo, String nome, String cognome, String IBAN, String filiale) {
        this.saldo = saldo;
        this.Cognome=cognome;
        this.Nome=nome;
        this.IBAN = IBAN;
        this.filiale = filiale;
    }

    public float getSaldo() {
        return saldo;
    }

    public void setCognome(String cognome) { Cognome = cognome; }

    public String getNome() {
        return Nome;
    }

    public void setNome(String nome) {
        Nome = nome;
    }

    public void setSaldo(float saldo) {
        this.saldo = saldo;
    }

    public String getCognome(){ return Cognome; }

    public String getIBAN(){return IBAN;}

    public String getFiliale(){return filiale;}

    public boolean addebita(Movimenti movimenti, Transazione transazione, float importo) {
        Objects.requireNonNull(movimenti,"movimenti");
        Objects.requireNonNull(transazione,"transazione");

        if (importo <= 0) {
            System.out.println("Valore per l'importo minore di zero");
            return false;
        } else if (importo > saldo) {
            System.out.println("Valore per l'importo maggire del saldo attuale");
            return false;
        }
        saldo -= importo;
        transazione.registra(LocalDateTime.now(),importo);
        movimenti.aggiungi(transazione);
        return true;
    }
}
