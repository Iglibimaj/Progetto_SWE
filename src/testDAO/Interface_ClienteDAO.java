package testDAO;
import java.sql.Connection;
import java.sql.SQLException;

public interface Interface_ClienteDAO {
    DatiCliente trovaOCrea(Connection connessione, String email, String cellulare) throws SQLException;

    record DatiCliente(int idCliente, String nome, String cognome){}
}
