package it.tombolone;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Stato della partita: il sacchetto dei numeri rimasti e la sequenza degli estratti. */
public final class Estrazione {

    public static final int MAX = 90;

    private final Random random;
    private final List<Integer> sacchetto = new ArrayList<>();
    private final List<Integer> estratti = new ArrayList<>();

    public Estrazione() {
        this(new Random());
    }

    public Estrazione(Random random) {
        this.random = random;
        nuovaPartita();
    }

    public void nuovaPartita() {
        sacchetto.clear();
        estratti.clear();
        for (int i = 1; i <= MAX; i++) {
            sacchetto.add(i);
        }
        Collections.shuffle(sacchetto, random);
    }

    /** @return il numero estratto, oppure -1 se il sacchetto è vuoto */
    public int estrai() {
        if (sacchetto.isEmpty()) {
            return -1;
        }
        int n = sacchetto.removeLast();
        estratti.add(n);
        return n;
    }

    /** Rimette nel sacchetto l'ultimo numero estratto (per correggere un errore). */
    public int annullaUltimo() {
        if (estratti.isEmpty()) {
            return -1;
        }
        int n = estratti.removeLast();
        sacchetto.add(random.nextInt(sacchetto.size() + 1), n);
        return n;
    }

    public boolean isEstratto(int n) {
        return estratti.contains(n);
    }

    public int ultimo() {
        return estratti.isEmpty() ? -1 : estratti.getLast();
    }

    public List<Integer> estratti() {
        return Collections.unmodifiableList(estratti);
    }

    public boolean finita() {
        return sacchetto.isEmpty();
    }
}
