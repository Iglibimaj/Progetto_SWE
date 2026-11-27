package testDAO;

import testModel.Transazione;
import testModel.Bonifico;
import testModel.Ricarica_Prepagata;
import testModel.Ricarica_Telefonica;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class TransazioneDAO implements Interface_TransazioneDAO {
    @Override
    public List<Transazione> trovaPerConto(Connection connessione, int idConto) throws SQLException {
        String sql = "SELECT tipo, data, importo, nome_beneficiario, iban_dest, causale, "
                + "id_carta, numero_telefonico, operatore_telefonico "
                + "FROM transazioni WHERE id_conto = ? ORDER BY data, id_transazione";
        List<Transazione> transazioni = new ArrayList<>();
        try (PreparedStatement cerca = connessione.prepareStatement(sql)) {
            cerca.setInt(1, idConto);
            try (ResultSet risultati = cerca.executeQuery()) {
                while (risultati.next()) {
                    float importo = risultati.getFloat("importo");
                    LocalDateTime data = risultati.getTimestamp("data").toLocalDateTime();
                    Transazione transazione;
                    switch (risultati.getString("tipo")) {
                        case "bonifico":
                            transazione = new Bonifico(
                                    risultati.getString("nome_beneficiario"),
                                    risultati.getString("iban_dest"),
                                    importo,
                                    risultati.getString("causale")
                            );
                            break;
                        case "ricarica_prepagata":
                            transazione = new Ricarica_Prepagata(
                                    risultati.getInt("id_carta"),
                                    risultati.getString("nome_beneficiario"),
                                    importo
                            );
                            break;
                        case "ricarica_telefonica":
                            transazione = new Ricarica_Telefonica(
                                    risultati.getString("numero_telefonico"),
                                    Ricarica_Telefonica.Operatore.valueOf(
                                            risultati.getString("operatore_telefonico")
                                    )
                            );
                            break;
                        default:
                            throw new SQLException("Tipo di transazione sconosciuto nel database.");
                    }
                    transazione.registra(data, importo);
                    transazioni.add(transazione);
                }
            }
        }
        return transazioni;
    }

    @Override
    public void inserisci(Connection connessione, int idConto, Transazione transazione,
                          float importo, LocalDateTime data) throws SQLException {
        String tipo;
        if (transazione instanceof Bonifico) {
            tipo = "bonifico";
        } else if (transazione instanceof Ricarica_Prepagata) {
            tipo = "ricarica_prepagata";
        } else if (transazione instanceof Ricarica_Telefonica) {
            tipo = "ricarica_telefonica";
        } else {
            throw new SQLException("Tipo di transazione non supportato.");
        }

        String sql = "INSERT INTO transazioni "
                + "(id_conto, tipo, data, importo, nome_beneficiario, iban_dest, causale, "
                + "id_carta, numero_telefonico, operatore_telefonico) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement inserisci = connessione.prepareStatement(sql)) {
            inserisci.setInt(1, idConto);
            inserisci.setString(2, tipo);
            inserisci.setTimestamp(3, Timestamp.valueOf(data));
            inserisci.setFloat(4, importo);
            inserisci.setNull(5, java.sql.Types.VARCHAR);
            inserisci.setNull(6, java.sql.Types.VARCHAR);
            inserisci.setNull(7, java.sql.Types.VARCHAR);
            inserisci.setNull(8, java.sql.Types.INTEGER);
            inserisci.setNull(9, java.sql.Types.VARCHAR);
            inserisci.setNull(10, java.sql.Types.VARCHAR);

            if (transazione instanceof Bonifico bonifico) {
                inserisci.setString(5, bonifico.getNomeBeneficiario());
                inserisci.setString(6, bonifico.getIbanDestinatario());
                inserisci.setString(7, bonifico.getCausale());
            } else if (transazione instanceof Ricarica_Prepagata ricarica) {
                inserisci.setString(5, ricarica.getNomeBeneficiario());
                inserisci.setInt(8, ricarica.getIdCarta());
            } else if (transazione instanceof Ricarica_Telefonica ricarica) {
                inserisci.setString(9, ricarica.getNumeroTelefonico());
                inserisci.setString(10, ricarica.getOperatoreTelefonico().name());
            }
            inserisci.executeUpdate();
        }
    }
}
