public class Transazioni {
    protected float saldo;

    public void bonifico_in_entrata(int ammontare) {
        if (ammontare <= 0) {
            System.out.println("'ammontare deve essere positivo");
            return;
        }
        saldo += ammontare;
    }

    public float getSaldo(){
        return saldo;
    }
}