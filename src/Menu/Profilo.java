package Menu;
import Model.Conto;
public class Profilo {
    private String Nome;
    private String Cognome;
    private String Email;
    private int Cellulare;

    Profilo(Conto conto, String email,int cellulare){
        this.Nome=conto.getNome();
        this.Cognome=conto.getCognome();
        this.Email=email;
        this.Cellulare=cellulare;
    }
}
