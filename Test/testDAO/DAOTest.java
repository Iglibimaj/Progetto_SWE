package testDAO;

import DAO.ClienteDAO;
import DAO.ContoDAO;
import DAO.TransazioneDAO;
import Model.Bonifico;
import Model.Transazione;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class DAOTest {
    @Test
    void trovaOCreaCliente() throws Exception {
        Jdbc jdbc = new Jdbc(Map.of("id_cliente", 8, "nome", "Ada", "cognome", "Rossi"));
        var cliente = new ClienteDAO().trovaOCrea(
                jdbc.connection, "ada@example.com", "3331234567");

        assertEquals(8, cliente.idCliente());
        assertEquals("Ada", cliente.nome());
    }

    @Test
    void creaConto() throws Exception {
        Jdbc jdbc = new Jdbc(Map.of("id_conto", 4, "saldo", 500.0f));
        var conto = new ContoDAO().crea(jdbc.connection, 8);

        assertEquals(4, conto.idConto());
        assertEquals(500.0f, conto.saldo());
    }

    @Test
    void trovaContoPerCliente() throws Exception {
        Jdbc jdbc = new Jdbc(Map.of(
                "id_conto", 4,
                "saldo", 420.5f,
                "iban", "IT00CONTO",
                "filiale", "Firenze"
        ));

        var conto = new ContoDAO().trovaPerCliente(jdbc.connection, 8);

        assertTrue(conto.isPresent());
        assertEquals(4, conto.get().idConto());
        assertEquals(420.5f, conto.get().saldo());
        assertEquals("IT00CONTO", conto.get().iban());
        assertEquals("Firenze", conto.get().filiale());
    }

    @Test
    void verificaSaldoSufficiente() throws Exception {
        Jdbc jdbc = new Jdbc(Map.of("saldo", 430.0f), Map.of(), Map.of("esiste", 1));
        ContoDAO conti = new ContoDAO();

        assertEquals(Optional.of(430.0f), conti.addebita(jdbc.connection, 4, 70.0f));
        assertTrue(conti.addebita(jdbc.connection, 4, 500.0f).isEmpty());
    }

    @Test
    void leggeTransazioniPerConto() throws Exception {
        LocalDateTime data = LocalDateTime.of(2026, 11, 11, 19, 30);
        Jdbc jdbc = new Jdbc(Map.of("tipo", "bonifico", "data", Timestamp.valueOf(data),
                "importo", 35.0f, "nome_beneficiario", "Mario Hopper",
                "iban_dest", "IT00DEST", "causale", "Fattura"));
        TransazioneDAO transazioni = new TransazioneDAO();
        List<Transazione> lette = transazioni.trovaPerConto(jdbc.connection, 4);
        assertEquals(1, lette.size());
        Bonifico letto = assertInstanceOf(Bonifico.class, lette.get(0));
        assertEquals("Mario Hopper", letto.getNomeBeneficiario());
        assertEquals("IT00DEST", letto.getIbanDestinatario());
        assertEquals(data, letto.getData());
        assertEquals(35, letto.getImporto());
    }

    private static final class Jdbc {
        private final ArrayDeque<Map<String, Object>> righe = new ArrayDeque<>();
        private final List<String> query = new ArrayList<>();
        private final List<Map<Integer, Object>> parametri = new ArrayList<>();
        private int aggiornamenti;
        private final Connection connection;

        @SafeVarargs
        private Jdbc(Map<String, Object>... righe) {
            this.righe.addAll(List.of(righe));
            connection = proxy(Connection.class, (method, args) -> {
                if (!method.equals("prepareStatement")) {
                    return null;
                }
                query.add((String) args[0]);
                Map<Integer, Object> valori = new HashMap<>();
                parametri.add(valori);
                return proxy(java.sql.PreparedStatement.class, (nomeMetodo, valoriMetodo) -> {
                    if (nomeMetodo.startsWith("set") && valoriMetodo.length >= 2
                            && valoriMetodo[0] instanceof Integer indice) {
                        valori.put(indice, valoriMetodo[1]);
                        return null;
                    }
                    return switch (nomeMetodo) {
                        case "executeQuery" -> resultSet(this.righe.isEmpty()
                                ? Map.of() : this.righe.removeFirst());
                        case "executeUpdate" -> {
                            aggiornamenti++;
                            yield 1;
                        }
                        default -> null;
                    };
                });
            });
        }

        private static ResultSet resultSet(Map<String, Object> riga) {
            boolean[] letta = {false};
            return proxy(ResultSet.class, (method, args) -> switch (method) {
                case "next" -> !letta[0] && (letta[0] = !riga.isEmpty());
                case "getInt" -> ((Number) riga.get(args[0])).intValue();
                case "getFloat" -> ((Number) riga.get(args[0])).floatValue();
                case "getString", "getTimestamp" -> riga.get(args[0]);
                default -> null;
            });
        }

        @SuppressWarnings("unchecked")
        private static <T> T proxy(Class<T> tipo, Invocazione invocazione) {
            return (T) Proxy.newProxyInstance(tipo.getClassLoader(), new Class<?>[]{tipo},
                    (proxy, metodo, args) -> invocazione.esegui(metodo.getName(), args));
        }
    }

    @FunctionalInterface
    private interface Invocazione {
        Object esegui(String metodo, Object[] argomenti) throws Throwable;
    }
}
