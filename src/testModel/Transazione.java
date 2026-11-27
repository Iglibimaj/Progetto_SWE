package testModel;
import java.time.LocalDateTime;

public interface Transazione {
    LocalDateTime getData();
    float getImporto();
    void registra(LocalDateTime data, float importo);}

