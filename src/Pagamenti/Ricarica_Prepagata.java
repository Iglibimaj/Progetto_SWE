package Pagamenti;
import Home.Conto;

public class Ricarica_Prepagata {
    private int ID_carta;
    private String nome_beneficiario;
    private float importo;

    Ricarica_Prepagata(Conto conto, int Id_carta, String nome_beneficiario, float importo){
        this.ID_carta=Id_carta;
        this.nome_beneficiario=nome_beneficiario;
        this.importo=importo;
    }
    public void ricarica_prepagata(Conto conto, int ID_carta, String nome_beneficiario, float importo) {
        conto.addebita(importo);
    }
}
