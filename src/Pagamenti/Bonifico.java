package Pagamenti;
import Home.Conto;
import Home.Movimenti;
public class Bonifico {
    private String nome_beneficiario;
    private int IBAN_dest;
    private int importo;
    private String casuale;

    Bonifico(String nome_beneficiario, int IBAN_dest, int importo, String casuale){
        this.nome_beneficiario=nome_beneficiario;
        this.IBAN_dest =IBAN_dest;
        this.importo=importo;
        this.casuale=casuale;
    }

    public void bonifico_in_uscita(Conto conto, String nome_beneficiario, String IBAN, int importo, String casuale) {
        conto.addebita();
    }

}
