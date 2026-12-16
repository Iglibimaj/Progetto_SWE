import DAO.BancaRepository;
import Controller.BancaController;
import View.MenuGUI;

public class Main {
    public static void main(String[] args) {
        BancaController bancaController = new BancaController(new BancaRepository());
        javax.swing.SwingUtilities.invokeLater(() ->
                new MenuGUI(bancaController).setVisible(true));
    }
}
