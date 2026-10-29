public class Ricarica_Telefonica {
    private String numero_telefonico;
    private String operatore_telefonico;

    public void ricarica(Transazioni conto, String numero_telefonico, String operatore_telefonico, float importo) {
        if (importo <= 0) {
            System.out.println("Importo deve essere positivo");
            return;
        }
        conto.saldo -= importo;
    }
}
