package Controller;

import Model.Ricarica_Telefonica;

public interface PagamentiOperations {
    boolean bonifico(String beneficiario, String iban, float importo, String causale);

    boolean ricaricaPrepagata(int idCarta, String intestatario, float importo);

    boolean ricaricaTelefonica(
            String numero, Ricarica_Telefonica.Operatore operatore, float importo
    );
}
