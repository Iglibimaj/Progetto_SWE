package DAO;

import DatabaseManager.Collegamento_database;
import Model.Conto;
import Model.Movimenti;
import Model.Transazione;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

public final class BancaRepository {
    private final ConnectionProvider connessioni;
    private final Interface_ClienteDAO interfaceClienteDAO;
    private final Interface_ContoDAO interfaceContoDAO;
    private final Interface_TransazioneDAO interfaceTransazioneDAO;

    public BancaRepository() {
        this(Collegamento_database.getInstance()::getConnection,
                new ClienteDAO(),
                new ContoDAO(),
                new TransazioneDAO());
    }

    public BancaRepository(ConnectionProvider connessioni, Interface_ClienteDAO interfaceClienteDAO,
                           Interface_ContoDAO interfaceContoDAO, Interface_TransazioneDAO interfaceTransazioneDAO) {
        this.connessioni = Objects.requireNonNull(connessioni, "connessioni");
        this.interfaceClienteDAO = Objects.requireNonNull(interfaceClienteDAO, "interfaceClienteDAO");
        this.interfaceContoDAO = Objects.requireNonNull(interfaceContoDAO, "interfaceContoDAO");
        this.interfaceTransazioneDAO = Objects.requireNonNull(interfaceTransazioneDAO, "interfaceTransazioneDAO");
    }

    public DatiAvvio caricaOCreaConto(String email, String cellulare) throws SQLException {
        try (Connection connessione = connessioni.apri()) {
            connessione.setAutoCommit(false);
            try {
                Interface_ClienteDAO.DatiCliente cliente = interfaceClienteDAO.trovaOCrea(connessione, email, cellulare);
                Optional<Interface_ContoDAO.DatiConto> contoEsistente = interfaceContoDAO.trovaPerCliente(connessione, cliente.idCliente());
                Interface_ContoDAO.DatiConto datiConto = contoEsistente.isPresent() ? contoEsistente.get() : interfaceContoDAO.crea(connessione, cliente.idCliente());

                Conto conto = new Conto(datiConto.saldo(), cliente.nome(), cliente.cognome(), datiConto.iban(), datiConto.filiale(), datiConto.idConto());
                Movimenti movimenti = new Movimenti();
                for (Transazione transazione : interfaceTransazioneDAO.trovaPerConto(connessione, datiConto.idConto())) {
                    movimenti.aggiungi(transazione);
                }
                connessione.commit();
                return new DatiAvvio(conto, movimenti, email, cellulare);
            } catch (SQLException | RuntimeException errore) {
                connessione.rollback();
                throw errore;
            }
        }
    }

    public Optional<DatiAvvio> autentica(String email, String password) throws SQLException {
        String cellulare;
        try (Connection connessione = connessioni.apri();
             PreparedStatement cerca = connessione.prepareStatement(
                     "SELECT c.cellulare FROM clienti c "
                             + "JOIN credenziali cred USING (id_cliente) "
                             + "WHERE c.email = ? AND cred.password = ?")) {
            cerca.setString(1, email);
            cerca.setString(2, password);
            try (ResultSet risultato = cerca.executeQuery()) {
                if (!risultato.next()) {
                    return Optional.empty();
                }
                cellulare = risultato.getString("cellulare");
            }
        }
        return Optional.of(caricaOCreaConto(email, cellulare));
    }

    public Optional<EsitoAddebito> registraAddebito(
            int idConto, Transazione transazione, float importo
    ) throws SQLException {
        try (Connection connessione = connessioni.apri()) {
            connessione.setAutoCommit(false);
            try {
                Optional<Float> saldo = interfaceContoDAO.addebita(connessione, idConto, importo);
                if (saldo.isEmpty()) {
                    if (!interfaceContoDAO.esiste(connessione, idConto)) {
                        throw new SQLException("Il conto non esiste nel database.");
                    }
                    connessione.commit();
                    return Optional.empty();
                }

                LocalDateTime data = LocalDateTime.now();
                interfaceTransazioneDAO.inserisci(connessione, idConto, transazione, importo, data);
                connessione.commit();
                return Optional.of(new EsitoAddebito(saldo.get(), data));
            } catch (SQLException | RuntimeException errore) {
                connessione.rollback();
                throw errore;
            }
        }
    }

    @FunctionalInterface
    public interface ConnectionProvider {
        Connection apri() throws SQLException;
    }

    public record EsitoAddebito(float saldo, LocalDateTime data) {
    }

    public record DatiAvvio(Conto conto, Movimenti movimenti, String email, String cellulare) {
    }
}
