import testModel.Conto;
import testModel.Movimenti;
import testDAO.BancaRepository;
import testController.PagamentiController;
import testController.BancaController;
import View.MenuGUI;

import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
        BancaController BancaController = new BancaController(new BancaRepository());
        Conto conto;
        Movimenti movimenti;
        try {
            BancaRepository.DatiAvvio dati = BancaController.caricaOCreaConto(
                    "igli.bimaj@edu.unifi.it", "3331234567"
            );
            conto = dati.conto();
            movimenti = dati.movimenti();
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
        javax.swing.SwingUtilities.invokeLater(() ->
                new MenuGUI(
                        conto, movimenti, "igli.bimaj@edu.unifi.it", "3331234567",
                        pagamentiController
                ).setVisible(true)
        );
    }
}
