package DAO;

import DatabaseManager.Collegamento_database;
import Model.Conto;
import Model.Movimenti;
import Model.Transazione;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

public final class BancaRepository {
    private final ConnectionProvider connessioni;
    private final ClienteDAO clienteDAO;
    private final ContoDAO contoDAO;
    private final TransazioneDAO transazioneDAO;

    public BancaRepository() {
        this(Collegamento_database::apri,
                new PostgresClienteDAO(),
                new PostgresContoDAO(),
                new PostgresTransazioneDAO());
    }

    public BancaRepository(ConnectionProvider connessioni, ClienteDAO clienteDAO,
                           ContoDAO contoDAO, TransazioneDAO transazioneDAO) {
        this.connessioni = Objects.requireNonNull(connessioni, "connessioni");
        this.clienteDAO = Objects.requireNonNull(clienteDAO, "clienteDAO");
        this.contoDAO = Objects.requireNonNull(contoDAO, "contoDAO");
        this.transazioneDAO = Objects.requireNonNull(transazioneDAO, "transazioneDAO");
    }

    public DatiAvvio caricaOCreaConto(String email, String cellulare) throws SQLException {
        try (Connection connessione = connessioni.apri()) {
            connessione.setAutoCommit(false);
            try {
                ClienteDAO.DatiCliente cliente = clienteDAO.trovaOCrea(connessione, email, cellulare);
                Optional<ContoDAO.DatiConto> contoEsistente = contoDAO.trovaPerCliente(connessione, cliente.idCliente());
                ContoDAO.DatiConto datiConto = contoEsistente.isPresent() ? contoEsistente.get() : contoDAO.crea(connessione, cliente.idCliente());

                Conto conto = new Conto(datiConto.saldo(), cliente.nome(), cliente.cognome(), datiConto.iban(), datiConto.filiale(), datiConto.idConto());
                Movimenti movimenti = new Movimenti();
                for (Transazione transazione : transazioneDAO.trovaPerConto(connessione, datiConto.idConto())) {
                    movimenti.aggiungi(transazione);
                }
                connessione.commit();
                return new DatiAvvio(conto, movimenti);
            } catch (SQLException | RuntimeException errore) {
                connessione.rollback();
                throw errore;
            }
        }
    }

    public Optional<EsitoAddebito> registraAddebito(
            int idConto, Transazione transazione, float importo
    ) throws SQLException {
        try (Connection connessione = connessioni.apri()) {
            connessione.setAutoCommit(false);
            try {
                Optional<Float> saldo = contoDAO.addebita(connessione, idConto, importo);
                if (saldo.isEmpty()) {
                    if (!contoDAO.esiste(connessione, idConto)) {
                        throw new SQLException("Il conto non esiste nel database.");
                    }
                    connessione.commit();
                    return Optional.empty();
                }

                LocalDateTime data = LocalDateTime.now();
                transazioneDAO.inserisci(connessione, idConto, transazione, importo, data);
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

    public record DatiAvvio(Conto conto, Movimenti movimenti) {
    }
}
