package Pagamenti;
import Home.Conto;
import Home.Movimenti;
import Home.Transazione;
import java.time.LocalDateTime;

public class Ricarica_Telefonica implements Transazione {
    private String numero_telefonico;
    private String operatore_telefonico;
    private LocalDateTime data;
    private float importo;

    Ricarica_Telefonica(String numero_telefonico, String operatore_telefonico){
        this.numero_telefonico=numero_telefonico;
        this.operatore_telefonico=operatore_telefonico;
    }

    public boolean ricarica(Conto conto, Movimenti movimenti, String numero_telefonico, String operatore_telefonico, float importo) {
        this.numero_telefonico=numero_telefonico;
        this.operatore_telefonico=operatore_telefonico;
        this.importo=importo;
        return conto.addebita(movimenti,this, importo);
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
