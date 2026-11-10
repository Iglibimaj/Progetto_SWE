package Pagamenti;
import Home.Conto;
import Home.Movimenti;
import Home.Transazione;
import java.time.LocalDateTime;

public class Bonifico implements Transazione{
    private String nome_beneficiario;
    private int IBAN_destinazione;
    private float importo;
    private String casuale;
    private LocalDateTime data;

    Bonifico(String nome_beneficiario, int IBAN_dest, float importo, String casuale){
        this.nome_beneficiario=nome_beneficiario;
        this.IBAN_destinazione =IBAN_dest;
        this.importo=importo;
        this.casuale=casuale;
    }

    public boolean bonifico_in_uscita(Conto conto, Movimenti movimenti, String nome_beneficiario, String IBAN, float importo, String casuale) {
        this.nome_beneficiario=nome_beneficiario;
        this.IBAN_destinazione=IBAN_destinazione;
        this.importo=importo;
        return conto.addebita(movimenti,this,importo);
    }

    @Override
    public  LocalDateTime getData(){return data;}
    @Override
    public float getImporto(){return importo;}
    @Override
    public void registra(LocalDateTime data, float importo){
        this.data=data;
        this.importo=importo;
    }

}
