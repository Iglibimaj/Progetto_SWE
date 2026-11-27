package testModel;

import java.time.LocalDateTime;

public class Bonifico implements Transazione {
    private final String nome_beneficiario;
    private final String IBAN_dest;
    private float importo;
    private final String casuale;
    private LocalDateTime data;

    public Bonifico(String nome_beneficiario, String IBAN_dest, float importo, String casuale){
        this.nome_beneficiario=nome_beneficiario;
        this.IBAN_dest =IBAN_dest;
        this.importo=importo;
        this.casuale=casuale;
    }

    public String getNomeBeneficiario() {
        return nome_beneficiario;
    }

    public String getIbanDestinatario() {
        return IBAN_dest;
    }

    public String getCausale() {
        return casuale;
    }

    @Override
    public LocalDateTime getData() {
        return data;
    }

    @Override
    public float getImporto() {
        return importo;
    }

    @Override
    public void registra(LocalDateTime data, float importo) {
        this.data = data;
        this.importo = importo;
    }
}
