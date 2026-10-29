public class Bonifico {
    private String nome_beneficiario;
    private int IBAN;
    private int importo;
    private String casuale;

    public void bonifico_in_uscita(Transazioni conto, String nome_beneficiario, String IBAN, int importo, String casuale) {
        if (importo <= 0) {
            System.out.println("Importo deve essere positivo");
            return;
        }
        conto.saldo -= importo;
    }
}
