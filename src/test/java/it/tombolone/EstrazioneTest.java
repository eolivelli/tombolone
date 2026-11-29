package it.tombolone;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;

class EstrazioneTest {

    @Test
    void estraeTuttiINumeriUnaVolta() {
        Estrazione e = new Estrazione(new Random(42));
        Set<Integer> visti = new HashSet<>();
        for (int i = 0; i < 90; i++) {
            int n = e.estrai();
            assertTrue(n >= 1 && n <= 90);
            assertTrue(visti.add(n));
            assertEquals(n, e.ultimo());
        }
        assertTrue(e.finita());
        assertEquals(-1, e.estrai());
    }

    @Test
    void annullaRimetteIlNumero() {
        Estrazione e = new Estrazione(new Random(1));
        int a = e.estrai();
        int b = e.estrai();
        assertEquals(b, e.annullaUltimo());
        assertFalse(e.isEstratto(b));
        assertEquals(a, e.ultimo());
        assertEquals(1, e.estratti().size());
    }

    @Test
    void smorfiaCompleta() {
        for (Smorfia smorfia : Smorfia.values()) {
            for (int i = 1; i <= 90; i++) {
                assertNotNull(smorfia.voce(i).dialetto());
                assertNotNull(smorfia.voce(i).italiano());
            }
        }
    }
}
