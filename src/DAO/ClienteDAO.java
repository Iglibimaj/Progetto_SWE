package DAO;
import java.sql.Connection;
import java.sql.SQLException;

public interface ClienteDAO {
    DatiCliente trova_o_crea(Connection connessione, String email, String cellulare) throws SQLException;

    record DatiCliente(int idCliente, String nome, String cognome){}
}
