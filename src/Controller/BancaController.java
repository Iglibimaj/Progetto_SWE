package Controller;

import DAO.BancaRepository;
import Model.Conto;
import Model.Movimenti;
import Model.Transazione;

import java.sql.SQLException;
import java.util.Objects;
import java.util.Optional;

public final class BancaController {
    private final BancaRepository repository;

    public BancaController(BancaRepository repository) {
        this.repository = Objects.requireNonNull(repository, "repository");
    }

    public BancaRepository.DatiAvvio caricaOCreaConto(String email, String cellulare)
            throws SQLException {
        return repository.caricaOCreaConto(email, cellulare);
    }

    public Optional<BancaRepository.DatiAvvio> autentica(String email, String password)
            throws SQLException {
        if (email == null || email.isBlank() || password == null || password.isEmpty()) {
            return Optional.empty();
        }
        return repository.autentica(email.trim(), password);
    }

    public boolean eseguiPagamento(Conto conto, Movimenti movimenti, Transazione transazione, float importo) {
        Objects.requireNonNull(conto, "conto");
        Objects.requireNonNull(movimenti, "movimenti");
        Objects.requireNonNull(transazione, "transazione");
        if (!Float.isFinite(importo) || importo <= 0) {
            throw new IllegalArgumentException("L'importo deve essere maggiore di zero.");
        }

        try {
            Optional<BancaRepository.EsitoAddebito> esito =
                    repository.registraAddebito(conto.getIdConto(), transazione, importo);
            if (esito.isEmpty()) {
                return false;
            }
            BancaRepository.EsitoAddebito registrazione = esito.get();
            conto.aggiornaSaldo(registrazione.saldo());
            transazione.registra(registrazione.data(), importo);
            movimenti.aggiungi(transazione);
            return true;
        } catch (SQLException errore) {
            throw new IllegalStateException(
                    "Impossibile salvare il pagamento nel database: " + errore.getMessage(),
                    errore
            );
        }
    }
}
