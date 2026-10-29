package Pagamenti;
import Home.Conto;

public class Ricarica_Telefonica {
    private String numero_telefonico;
    private String operatore_telefonico;

    Ricarica_Telefonica(String numero_telefonico, String operatore_telefonico){
        this.numero_telefonico=numero_telefonico;
        this.operatore_telefonico=operatore_telefonico;
    }

    public void ricarica(Conto conto, String numero_telefonico, String operatore_telefonico, float importo) {
        conto.addebita(importo);
    }
}
