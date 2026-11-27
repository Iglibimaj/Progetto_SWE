package testDAO;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

public interface Interface_ContoDAO {
    Optional<DatiConto> trovaPerCliente(Connection connessione, int idCliente) throws SQLException;

    DatiConto crea(Connection connessione, int idCliente) throws SQLException;

    Optional<Float> addebita(Connection connessione, int idConto, float importo) throws SQLException;

    boolean esiste(Connection connessione, int idConto) throws SQLException;

    record DatiConto(int idConto, float saldo, String iban, String filiale) {
    }
}
