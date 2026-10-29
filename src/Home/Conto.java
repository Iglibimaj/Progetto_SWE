package Home;
import Home.Movimenti;
import Menu.*;
import Pagamenti.Bonifico;

public class Conto {
    private float saldo;
    private String Cognome;
    private String Nome;
    private String IBAN;
    private String filiale;

    Conto(float saldo, String nome, String cognome, String IBAN, String filiale) {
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

    public boolean addebita(Movimenti movimenti, Bonifico bonifico, float importo) {
        if (importo <= 0 || importo > saldo) {
            System.out.println("Valore per l'importo minore di zero");
            return false;
        } else if (importo > saldo) {
            System.out.println("Valore per l'importo maggire del saldo attuale");
            return false;
        }

        movimenti.lista.add();

        saldo -= importo;
        return true;
    }


}
