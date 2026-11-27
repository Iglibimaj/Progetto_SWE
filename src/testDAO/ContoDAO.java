package testDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
public final class ContoDAO implements Interface_ContoDAO {
    private static final float SALDO_INIZIALE = 500.0f;
    private static final String IBAN_INIZIALE = "IT5690042723";
    private static final String FILIALE_INIZIALE = "Siena";

    @Override
    public Optional<DatiConto> trovaPerCliente(Connection connessione, int idCliente)
            throws SQLException {
        try (PreparedStatement cerca = connessione.prepareStatement(
                "SELECT id_conto, saldo, iban, filiale FROM conti "
                        + "WHERE id_cliente = ? ORDER BY id_conto LIMIT 1")) {
            cerca.setInt(1, idCliente);
            try (ResultSet risultato = cerca.executeQuery()) {
                if (!risultato.next()) {
                    return Optional.empty();
                }
                return Optional.of(new DatiConto(
                        risultato.getInt("id_conto"),
                        risultato.getFloat("saldo"),
                        risultato.getString("iban"),
                        risultato.getString("filiale")
                ));
            }
        }
    }

    @Override
    public DatiConto crea(Connection connessione, int idCliente) throws SQLException {
        try (PreparedStatement crea = connessione.prepareStatement(
                "INSERT INTO conti (id_cliente, iban, filiale, saldo) "
                        + "VALUES (?, ?, ?, ?) RETURNING id_conto, saldo")) {
            crea.setInt(1, idCliente);
            crea.setString(2, IBAN_INIZIALE);
            crea.setString(3, FILIALE_INIZIALE);
            crea.setFloat(4, SALDO_INIZIALE);
            try (ResultSet risultato = crea.executeQuery()) {
                if (!risultato.next()) {
                    throw new SQLException("Impossibile creare il conto.");
                }
                return new DatiConto(
                        risultato.getInt("id_conto"),
                        risultato.getFloat("saldo"),
                        IBAN_INIZIALE,
                        FILIALE_INIZIALE
                );
            }
        }
    }

    @Override
    public Optional<Float> addebita(Connection connessione, int idConto, float importo)
            throws SQLException {
        try (PreparedStatement aggiorna = connessione.prepareStatement(
                "UPDATE conti SET saldo = saldo - ? "
                        + "WHERE id_conto = ? AND saldo >= ? RETURNING saldo")) {
            aggiorna.setFloat(1, importo);
            aggiorna.setInt(2, idConto);
            aggiorna.setFloat(3, importo);
            try (ResultSet risultato = aggiorna.executeQuery()) {
                return risultato.next()
                        ? Optional.of(risultato.getFloat("saldo"))
                        : Optional.empty();
            }
        }
    }

    @Override
    public boolean esiste(Connection connessione, int idConto) throws SQLException {
        try (PreparedStatement cerca = connessione.prepareStatement(
                "SELECT 1 FROM conti WHERE id_conto = ?")) {
            cerca.setInt(1, idConto);
            try (ResultSet risultato = cerca.executeQuery()) {
                return risultato.next();
            }
        }
    }
}
