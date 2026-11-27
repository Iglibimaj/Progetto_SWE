package testDAO;
import testModel.Transazione;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
public interface Interface_TransazioneDAO {
    List<Transazione> trovaPerConto(Connection connessione, int idConto) throws SQLException;

    void inserisci(Connection connessione, int idConto, Transazione transazione,
                   float importo, LocalDateTime data) throws SQLException;
}