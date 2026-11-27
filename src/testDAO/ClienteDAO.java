package testDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class ClienteDAO implements Interface_ClienteDAO {
    @Override
    public DatiCliente trovaOCrea(Connection connessione, String email, String cellulare)
            throws SQLException {
        try (PreparedStatement inserisci = connessione.prepareStatement(
                "INSERT INTO clienti (nome, cognome, email, cellulare) "
                        + "VALUES (?, ?, ?, ?) ON CONFLICT (email) DO NOTHING")) {
            inserisci.setString(1, "Igli");
            inserisci.setString(2, "Bimaj");
            inserisci.setString(3, email);
            inserisci.setString(4, cellulare);
            inserisci.executeUpdate();
        }

        try (PreparedStatement cerca = connessione.prepareStatement(
                "SELECT id_cliente, nome, cognome FROM clienti WHERE email = ? FOR UPDATE")) {
            cerca.setString(1, email);
            try (ResultSet risultato = cerca.executeQuery()) {
                if (!risultato.next()) {
                    throw new SQLException("Impossibile trovare il cliente dopo la creazione.");
                }
                return new DatiCliente(
                        risultato.getInt("id_cliente"),
                        risultato.getString("nome"),
                        risultato.getString("cognome")
                );
            }
        }
    }
}
