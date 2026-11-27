package testController;

import Controller.BancaController;
import Controller.PagamentiController;
import DAO.BancaRepository;
import DAO.Interface_ClienteDAO;
import DAO.Interface_ContoDAO;
import DAO.Interface_TransazioneDAO;
import Model.Bonifico;
import Model.Conto;
import Model.Movimenti;
import Model.Ricarica_Prepagata;
import Model.Ricarica_Telefonica;
import Model.Transazione;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class PagamentiControllerTest {
    @Test
    void esegueBonifico() {
        Fixture fixture = new Fixture();

        assertTrue(fixture.controller.bonifico("Ada", "IT00DEST", 25.0f, "Affitto"));
        Bonifico bonifico = assertInstanceOf(Bonifico.class, fixture.movimenti.getLista().get(0));

        assertEquals(475, fixture.conto.getSaldo());
        assertEquals("Ada", bonifico.getNomeBeneficiario());
        assertEquals("IT00DEST", bonifico.getIbanDestinatario());
        assertEquals("Affitto", bonifico.getCausale());
        assertEquals(25, bonifico.getImporto());
        assertNotNull(bonifico.getData());
    }

    @Test
    void esegueRicaricaPrepagata() {
        Fixture fixture = new Fixture();

        assertTrue(fixture.controller.ricaricaPrepagata(1234, "Mario", 10));
        Ricarica_Prepagata ricarica =
                assertInstanceOf(Ricarica_Prepagata.class, fixture.movimenti.getLista().get(0));

        assertEquals(490, fixture.conto.getSaldo());
        assertEquals(1234, ricarica.getIdCarta());
        assertEquals("Mario", ricarica.getNomeBeneficiario());
        assertEquals(10, ricarica.getImporto());
    }

    @Test
    void esegueRicaricaTelefonica() {
        Fixture fixture = new Fixture();

        assertTrue(fixture.controller.ricaricaTelefonica(
                "3331234567", Ricarica_Telefonica.Operatore.WINDTRE, 5));
        Ricarica_Telefonica ricarica =
                assertInstanceOf(Ricarica_Telefonica.class, fixture.movimenti.getLista().get(0));

        assertEquals(495, fixture.conto.getSaldo());
        assertEquals("3331234567", ricarica.getNumeroTelefonico());
        assertEquals(Ricarica_Telefonica.Operatore.WINDTRE, ricarica.getOperatoreTelefonico());
        assertEquals(5, ricarica.getImporto());
    }

    @Test
    void rifiutaPagamentoConSaldoInsufficiente() {
        Fixture fixture = new Fixture();
        assertFalse(fixture.controller.bonifico("Ada", "IT00DEST", 600, "Importo alto"));
        assertEquals(500, fixture.conto.getSaldo());
        assertTrue(fixture.movimenti.getLista().isEmpty());
    }

    private static final class Fixture {
        private final Conto conto = new Conto(500, "Ada", "Rossi", "IT00CONTO", "Roma", 3);
        private final Movimenti movimenti = new Movimenti();
        private final PagamentiController controller;

        private Fixture() {
            Interface_ContoDAO conti = new Interface_ContoDAO() {
                @Override
                public Optional<DatiConto> trovaPerCliente(Connection connessione, int idCliente) {
                    return Optional.of(new DatiConto(3, 500, "IT00CONTO", "Roma"));
                }

                @Override
                public DatiConto crea(Connection connessione, int idCliente) {
                    return new DatiConto(3, 500, "IT00CONTO", "Roma");
                }

                @Override
                public Optional<Float> addebita(Connection connessione, int idConto, float importo) {
                    if (importo > conto.getSaldo()) {
                        return Optional.empty();
                    }
                    float saldo = conto.getSaldo() - importo;
                    conto.aggiornaSaldo(saldo);
                    return Optional.of(saldo);
                }

                @Override
                public boolean esiste(Connection connessione, int idConto) {
                    return true;
                }
            };

            Interface_ClienteDAO clienti = (connessione, email, cellulare) ->
                    new Interface_ClienteDAO.DatiCliente(8, "Ada", "Rossi");
            Interface_TransazioneDAO transazioni = new Interface_TransazioneDAO() {
                @Override
                public List<Transazione> trovaPerConto(Connection connessione, int idConto) {
                    return List.of();
                }

                @Override
                public void inserisci(Connection connessione, int idConto,
                                      Transazione transazione, float importo,
                                      LocalDateTime data) {
                }
            };

            Connection connection = (Connection) Proxy.newProxyInstance(
                    Connection.class.getClassLoader(),
                    new Class<?>[]{Connection.class},
                    (proxy, method, args) -> {
                        if (method.getName().equals("close")
                                || method.getName().equals("commit")
                                || method.getName().equals("rollback")
                                || method.getName().equals("setAutoCommit")) {
                            return null;
                        }
                        return null;
                    });
            BancaRepository repository = new BancaRepository(
                    () -> connection, clienti, conti, transazioni);
            controller = new PagamentiController(
                    new BancaController(repository), conto, movimenti);
        }
    }
}
