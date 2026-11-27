package testModel;

import Model.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ModelliTest {
    private static final LocalDateTime DATA = LocalDateTime.of(2026, 11, 11, 19, 0);

    @Test
    void verificaBonifico() {
        Bonifico bonifico = new Bonifico("Ada Rossi", "IT00DEST", 40, "Fattura");
        bonifico.registra(DATA, 45);

        assertEquals("Ada Rossi", bonifico.getNomeBeneficiario());
        assertEquals("IT00DEST", bonifico.getIbanDestinatario());
        assertEquals("Fattura", bonifico.getCausale());
        assertEquals(DATA, bonifico.getData());
        assertEquals(45, bonifico.getImporto());
    }

    @Test
    void aggiornaSaldoContoESegnaNonValidi() {
        Conto conto = new Conto(100, "Ada", "Rossi", "IT00CONTO", "Roma", 3);
        conto.aggiornaSaldo(75.5f);

        assertEquals(75.5f, conto.getSaldo());
        assertEquals("Ada", conto.getNome());
        assertEquals("IT00CONTO", conto.getIBAN());
        assertEquals(3, conto.getIdConto());
        assertThrows(IllegalArgumentException.class, () -> conto.aggiornaSaldo(-1.0f));
    }

    @Test
    void mantieneMovimentiNonModificabili() {
        Movimenti movimenti = new Movimenti();
        Transazione bonificoMovimento = new Bonifico("Ada", "IT00DEST", 5, "Uno");
        Transazione ricaricaMovimento = new Ricarica_Prepagata(17, "Mario", 10);
        movimenti.aggiungi(bonificoMovimento);
        movimenti.aggiungi(ricaricaMovimento);
        assertEquals(List.of(bonificoMovimento, ricaricaMovimento), movimenti.getLista());
        assertThrows(UnsupportedOperationException.class,
                () -> movimenti.getLista().add(bonificoMovimento));
    }

    @Test
    void registraRicaricaPrepagata() {
        Ricarica_Prepagata ricarica = new Ricarica_Prepagata(123, "Mario Hopper", 20);
        LocalDateTime dataRicarica = DATA.plusMinutes(5);
        ricarica.registra(dataRicarica, 25.0f);

        assertEquals(123, ricarica.getIdCarta());
        assertEquals("Mario Hopper", ricarica.getNomeBeneficiario());
        assertEquals(dataRicarica, ricarica.getData());
        assertEquals(25, ricarica.getImporto());
    }

    @Test
    void registraRicaricaTelefonica() {
        Ricarica_Telefonica ricaricaTelefonica = new Ricarica_Telefonica(
                "3331234567", Ricarica_Telefonica.Operatore.Iliad);
        LocalDateTime dataTelefonica = DATA.plusMinutes(10);
        ricaricaTelefonica.registra(dataTelefonica, 10.0f);

        assertEquals("3331234567", ricaricaTelefonica.getNumeroTelefonico());
        assertEquals(Ricarica_Telefonica.Operatore.Iliad,
                ricaricaTelefonica.getOperatoreTelefonico());
        assertEquals(dataTelefonica, ricaricaTelefonica.getData());
        assertEquals(10, ricaricaTelefonica.getImporto());
    }

    @Test
    void rifiutaNumeroTelefonicoNullo() {
        assertThrows(IllegalArgumentException.class,
                () -> new Ricarica_Telefonica(null, Ricarica_Telefonica.Operatore.Tim));
    }
}
