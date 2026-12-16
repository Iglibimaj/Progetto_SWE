import Model.Conto;
import Model.Movimenti;
import DAO.BancaRepository;
import Controller.PagamentiController;
import Controller.BancaController;
import View.MenuGUI;

import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
        BancaController BancaController = new BancaController(new BancaRepository());
        Conto conto;
        Movimenti movimenti;
        String email = "igli.bimaj@edu.unifi.it";
        String cellulare = "3331234567";
        try {
            BancaRepository.DatiAvvio dati = BancaController.caricaOCreaConto(
                    email, cellulare
            );
            conto = dati.conto();
            movimenti = dati.movimenti();
            email = dati.email();
            cellulare = dati.cellulare();
        } catch (SQLException | IllegalStateException errore) {
            javax.swing.JOptionPane.showMessageDialog(
                    null,
                    "Impossibile collegarsi al database PostgreSQL: " + errore.getMessage()
                            + "\nControlla che il database 'prove' esista e che PGHOST, PGPORT, "
                            + "PGDATABASE, PGUSER e PGPASSWORD siano configurati.",
                    "Errore database",
                    javax.swing.JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        PagamentiController pagamentiController =
                new PagamentiController(BancaController, conto, movimenti);
        String emailCaricata = email;
        String cellulareCaricato = cellulare;
        javax.swing.SwingUtilities.invokeLater(() ->
                new MenuGUI(
                        conto, movimenti, emailCaricata, cellulareCaricato,
                        pagamentiController
                ).setVisible(true)
        );
    }
}
