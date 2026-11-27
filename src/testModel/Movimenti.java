package testModel;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

public class Movimenti {
    private final List<Transazione> lista=new ArrayList<>();

    public void aggiungi(Transazione transazione){lista.add(transazione);}

    public List<Transazione> getLista(){return Collections.unmodifiableList(lista); }
    }
