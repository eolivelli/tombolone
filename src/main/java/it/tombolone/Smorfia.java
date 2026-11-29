package it.tombolone;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

/**
 * Le smorfie disponibili: per ogni numero il nome in dialetto e in italiano.
 * I dati sono nei file {@code smorfia-*.txt} nelle risorse.
 */
public enum Smorfia {

    NAPOLETANA("Napoletana", "smorfia-napoletana.txt"),
    ROMAGNOLA("Romagnola", "smorfia-romagnola.txt");

    public record Voce(String dialetto, String italiano) {}

    private final String nome;
    private final Voce[] voci = new Voce[Estrazione.MAX + 1];

    Smorfia(String nome, String risorsa) {
        this.nome = nome;
        carica(risorsa);
    }

    private void carica(String risorsa) {
        try (InputStream in = Smorfia.class.getResourceAsStream(risorsa)) {
            if (in == null) {
                throw new IllegalStateException("Risorsa mancante: " + risorsa);
            }
            BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            String riga;
            while ((riga = reader.readLine()) != null) {
                riga = riga.strip();
                if (riga.isEmpty() || riga.startsWith("#")) {
                    continue;
                }
                String[] campi = riga.split("\\|");
                voci[Integer.parseInt(campi[0].strip())] = new Voce(campi[1].strip(), campi[2].strip());
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        for (int i = 1; i <= Estrazione.MAX; i++) {
            if (voci[i] == null) {
                throw new IllegalStateException(risorsa + ": manca il numero " + i);
            }
        }
    }

    public Voce voce(int numero) {
        if (numero < 1 || numero > Estrazione.MAX) {
            throw new IllegalArgumentException("Numero non valido: " + numero);
        }
        return voci[numero];
    }

    @Override
    public String toString() {
        return nome;
    }
}
