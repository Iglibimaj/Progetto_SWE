package DatabaseManager;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Collegamento_database {
    private static final Collegamento_database ISTANZA = new Collegamento_database();

    private Collegamento_database() {}

    public static Collegamento_database getInstance() {
        return ISTANZA;
    }

    public static Connection apri() throws SQLException {
        return ISTANZA.getConnection();
    }

    public Connection getConnection() throws SQLException {
        String password = System.getenv("PGPASSWORD");
        if (password == null || password.isEmpty()) {
            throw new IllegalStateException("Imposta la variabile d'ambiente PGPASSWORD.");
        }

        String host = variabileOPredefinito("PGHOST", "localhost");
        String porta = variabileOPredefinito("PGPORT", "5432");
        String database = variabileOPredefinito("PGDATABASE", "Progetto_SWE");
        String utente = variabileOPredefinito("PGUSER", "postgres");
        String url = "jdbc:postgresql://" + host + ":" + porta + "/" + database;

        return DriverManager.getConnection(url, utente, password);
    }

    private static String variabileOPredefinito(String nome, String valorePredefinito) {
        String valore = System.getenv(nome);
        return valore == null || valore.isEmpty() ? valorePredefinito : valore;
    }
}
