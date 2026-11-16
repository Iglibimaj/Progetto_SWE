package Model;

import Model.Transazione;
import java.time.LocalDateTime;

public class Ricarica_Telefonica implements Transazione {
    private final String numero_telefonico;
    private final Operatore operatore_telefonico;
    private float importo;
    private LocalDateTime data;

    public enum Operatore {
        coopVoce, WINDTRE, Tim, Amplifon, Vodafone, Fastweb, Iliad
    }

    public Ricarica_Telefonica(String numero_telefonico, Operatore operatore_telefonico) {
        validaNumeroTelefonico(numero_telefonico);
        this.numero_telefonico=numero_telefonico;
        this.operatore_telefonico=operatore_telefonico;
    }

    public String getNumeroTelefonico() {
        return numero_telefonico;
    }

    public Operatore getOperatoreTelefonico() {
        return operatore_telefonico;
    }

    private static void validaNumeroTelefonico(String numero) {
        if (numero == null || !numero.matches("[0-9]+")) {
            throw new IllegalArgumentException("Il numero telefonico deve contenere solo cifre.");
        }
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
