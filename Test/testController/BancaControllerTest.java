package testController;

import Controller.BancaController;
import DAO.BancaRepository;
import DAO.Interface_ClienteDAO;
import DAO.Interface_ContoDAO;
import DAO.Interface_TransazioneDAO;
import Model.Bonifico;
import Model.Transazione;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

class BancaControllerTest {
    @Test
    void caricaDatiConto() throws Exception {
        BancaRepository.DatiAvvio dati = caricaDatiAvvio();

        assertEquals("Ada", dati.conto().getNome());
        assertEquals("Rossi", dati.conto().getCognome());
        assertEquals("IT00CONTO", dati.conto().getIBAN());
        assertEquals("Firenze", dati.conto().getFiliale());
        assertEquals(420.5f, dati.conto().getSaldo());
    }

    @Test
    void caricaDatiPersonali() throws Exception {
        BancaRepository.DatiAvvio dati = caricaDatiAvvio();

        assertEquals("Ada", dati.conto().getNome());
        assertEquals("Rossi", dati.conto().getCognome());
        assertEquals("ada@example.com", dati.email());
        assertEquals("3331234567", dati.cellulare());
        assertEquals("Firenze", dati.conto().getFiliale());
        assertEquals("IT00CONTO", dati.conto().getIBAN());
    }

    @Test
    void caricaMovimenti() throws Exception {
        BancaRepository.DatiAvvio dati = caricaDatiAvvio();

        assertEquals(1, dati.movimenti().getLista().size());
        Bonifico movimento = assertInstanceOf(
                Bonifico.class, dati.movimenti().getLista().get(0));
        assertEquals(LocalDateTime.of(2026, 11, 11, 19, 30), movimento.getData());
        assertEquals(35.0f, movimento.getImporto());
    }

    @Test
    void autenticaConCredenzialiCorrette() throws Exception {
        BancaController controller = creaControllerAutenticazione(true, new AtomicBoolean());

        Optional<BancaRepository.DatiAvvio> risultato =
                controller.autentica(" ada@example.com ", "Password123");

        assertTrue(risultato.isPresent());
        assertEquals("Ada", risultato.get().conto().getNome());
        assertEquals("Rossi", risultato.get().conto().getCognome());
        assertEquals("ada@example.com", risultato.get().email());
        assertEquals("3331234567", risultato.get().cellulare());
    }

    @Test
    void rifiutaCredenzialiErrate() throws Exception {
        AtomicBoolean clienteCaricato = new AtomicBoolean();
        BancaController controller = creaControllerAutenticazione(false, clienteCaricato);

        Optional<BancaRepository.DatiAvvio> risultato =
                controller.autentica("ada@example.com", "passwordErrata");

        assertFalse(risultato.isPresent());
        assertFalse(clienteCaricato.get());
    }

    private static BancaController creaControllerAutenticazione(
            boolean credenzialiCorrette, AtomicBoolean clienteCaricato
    ) {
        Interface_ClienteDAO clienti = (connessione, email, cellulare) -> {
            clienteCaricato.set(true);
            assertEquals("ada@example.com", email);
            assertEquals("3331234567", cellulare);
            return new Interface_ClienteDAO.DatiCliente(8, "Ada", "Rossi");
        };
        Interface_ContoDAO conti = new Interface_ContoDAO() {
            @Override
            public Optional<DatiConto> trovaPerCliente(Connection connessione, int idCliente) {
                return Optional.of(new DatiConto(4, 420.5f, "IT00CONTO", "Firenze"));
            }

            @Override
            public DatiConto crea(Connection connessione, int idCliente) {
                throw new AssertionError("Il conto esistente non deve essere ricreato.");
            }

            @Override
            public Optional<Float> addebita(Connection connessione, int idConto, float importo) {
                throw new UnsupportedOperationException();
            }

            @Override
            public boolean esiste(Connection connessione, int idConto) {
                throw new UnsupportedOperationException();
            }
        };
        Interface_TransazioneDAO transazioni = new Interface_TransazioneDAO() {
            @Override
            public List<Transazione> trovaPerConto(Connection connessione, int idConto) {
                return List.of();
            }

            @Override
            public void inserisci(Connection connessione, int idConto,
                                  Transazione transazione, float importo, LocalDateTime data) {
                throw new UnsupportedOperationException();
            }
        };

        Connection connessione = (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, metodo, argomenti) -> {
                    if (metodo.getName().equals("prepareStatement")) {
                        return creaStatementAutenticazione(credenzialiCorrette);
                    }
                    return null;
                }
        );
        BancaRepository repository = new BancaRepository(
                () -> connessione, clienti, conti, transazioni);
        return new BancaController(repository);
    }

    private static PreparedStatement creaStatementAutenticazione(boolean credenzialiCorrette) {
        Map<Integer, String> parametri = new java.util.HashMap<>();
        return (PreparedStatement) Proxy.newProxyInstance(
                PreparedStatement.class.getClassLoader(),
                new Class<?>[]{PreparedStatement.class},
                (proxy, metodo, argomenti) -> {
                    if (metodo.getName().equals("setString")) {
                        parametri.put((Integer) argomenti[0], (String) argomenti[1]);
                        return null;
                    }
                    if (metodo.getName().equals("executeQuery")) {
                        assertEquals("ada@example.com", parametri.get(1));
                        assertTrue(parametri.get(2).equals("Password123")
                                || parametri.get(2).equals("passwordErrata"));
                        return creaResultSetAutenticazione(credenzialiCorrette);
                    }
                    return null;
                }
        );
    }

    private static ResultSet creaResultSetAutenticazione(boolean credenzialiCorrette) {
        boolean[] letta = {false};
        return (ResultSet) Proxy.newProxyInstance(
                ResultSet.class.getClassLoader(),
                new Class<?>[]{ResultSet.class},
                (proxy, metodo, argomenti) -> {
                    if (metodo.getName().equals("next")) {
                        if (letta[0] || !credenzialiCorrette) {
                            return false;
                        }
                        letta[0] = true;
                        return true;
                    }
                    if (metodo.getName().equals("getString")) {
                        return "3331234567";
                    }
                    return null;
                }
        );
    }

    private static BancaRepository.DatiAvvio caricaDatiAvvio() throws Exception {
        LocalDateTime data = LocalDateTime.of(2026, 11, 11, 19, 30);
        Bonifico bonifico = new Bonifico("Mario Hopper", "IT00DEST", 35.0f, "Fattura");
        bonifico.registra(data, 35.0f);

        Interface_ClienteDAO clienti = (connessione, email, cellulare) ->
                new Interface_ClienteDAO.DatiCliente(8, "Ada", "Rossi");
        Interface_ContoDAO conti = new Interface_ContoDAO() {
            @Override
            public Optional<DatiConto> trovaPerCliente(Connection connessione, int idCliente) {
                assertEquals(8, idCliente);
                return Optional.of(new DatiConto(4, 420.5f, "IT00CONTO", "Firenze"));
            }

            @Override
            public DatiConto crea(Connection connessione, int idCliente) {
                throw new AssertionError("Il conto esistente non deve essere ricreato.");
            }

            @Override
            public Optional<Float> addebita(Connection connessione, int idConto, float importo) {
                throw new UnsupportedOperationException();
            }

            @Override
            public boolean esiste(Connection connessione, int idConto) {
                throw new UnsupportedOperationException();
            }
        };
        Interface_TransazioneDAO transazioni = new Interface_TransazioneDAO() {
            @Override
            public List<Transazione> trovaPerConto(Connection connessione, int idConto) {
                assertEquals(4, idConto);
                return List.of(bonifico);
            }

            @Override
            public void inserisci(Connection connessione, int idConto,
                                  Transazione transazione, float importo, LocalDateTime data) {
                throw new UnsupportedOperationException();
            }
        };

        Connection connessione = (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, metodo, argomenti) -> null
        );
        BancaRepository repository = new BancaRepository(
                () -> connessione, clienti, conti, transazioni);
        return new BancaController(repository)
                .caricaOCreaConto("ada@example.com", "3331234567");
    }
}
