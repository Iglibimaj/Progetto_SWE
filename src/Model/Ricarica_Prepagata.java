package Model;

import java.time.LocalDateTime;

public class Ricarica_Prepagata implements Transazione{
    private final int ID_carta;
    private final String nome_beneficiario;
    private float importo;
    private LocalDateTime data;

    public Ricarica_Prepagata(Conto conto,Movimenti movimenti, int Id_carta, String nome_beneficiario, float importo){
        this.ID_carta=Id_carta;
        this.nome_beneficiario=nome_beneficiario;
        this.importo=importo;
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
