package Pagamenti;
import Home.Conto;
import Home.Movimenti;
import Home.Transazione;
import java.time.LocalDateTime;

public class Ricarica_Prepagata implements Transazione{
    private int ID_carta;
    private String nome_beneficiario;
    private float importo;
    private LocalDateTime data;

    public boolean ricarica_prepagata(Conto conto,Movimenti movimenti, int Id_carta, String nome_beneficiario, float importo){
        this.ID_carta=Id_carta;
        this.nome_beneficiario=nome_beneficiario;
        this.importo=importo;
        return conto.addebita(movimenti,this,importo);
    }
    @Override
    public LocalDateTime getData(){return data;}
    @Override
    public float getImporto(){return importo;}
    @Override
    public void registra(LocalDateTime data, float importo){
        this.data=data;
        this.importo=importo;
    }
}
