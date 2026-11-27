package testController;

import testModel.Conto;
import testModel.Movimenti;
import testModel.Bonifico;
import testModel.Ricarica_Prepagata;
import testModel.Ricarica_Telefonica;
import java.util.Objects;

public final class PagamentiController implements PagamentiOperations {
    private final BancaController bancaController;
    private final Conto conto;
    private final Movimenti movimenti;

    public PagamentiController(BancaController bancaController, Conto conto, Movimenti movimenti) {
        this.bancaController = Objects.requireNonNull(bancaController, "bancaController");
        this.conto = Objects.requireNonNull(conto, "conto");
        this.movimenti = Objects.requireNonNull(movimenti, "movimenti");
    }

    @Override
    public boolean bonifico(String beneficiario, String iban, float importo, String causale) {
        Bonifico bonifico = new Bonifico(beneficiario, iban, importo, causale);
        return bancaController.eseguiPagamento(conto, movimenti, bonifico, importo);
    }

    @Override
    public boolean ricaricaPrepagata(int idCarta, String intestatario, float importo) {
        Ricarica_Prepagata ricarica =
                new Ricarica_Prepagata(idCarta, intestatario, importo);
        return bancaController.eseguiPagamento(conto, movimenti, ricarica, importo);
    }

    @Override
    public boolean ricaricaTelefonica(
            String numero, Ricarica_Telefonica.Operatore operatore, float importo
    ) {
        Ricarica_Telefonica ricarica = new Ricarica_Telefonica(numero, operatore);
        return bancaController.eseguiPagamento(conto, movimenti, ricarica, importo);
    }
}
