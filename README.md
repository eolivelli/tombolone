# Tombolone

Tabellone per la tombola, pensato per essere proiettato in una stanza con bambini.

- Tabellone con i 90 numeri (9 righe da 10, divise nelle 6 cartelle tradizionali)
- Il numero estratto viene mostrato in grande con la sua voce della Smorfia, napoletana o romagnola (si sceglie dal selettore)
- Barra in basso con gli ultimi numeri estratti

![Tombolone](docs/screenshot.png)

## Smorfia

Le voci sono nei file `src/main/resources/it/tombolone/smorfia-*.txt` (formato `numero|dialetto|italiano`).
Nella smorfia romagnola solo il 23 (e' pataca), il 36 (e' sburòn) e il 90 (la paura) vengono dalla tradizione;
le altre voci sono traduzioni in dialetto della smorfia napoletana: correzioni benvenute!

## Avvio

Richiede JDK 21 e Maven.

```
mvn package
java -jar target/tombolone-1.0.0-SNAPSHOT.jar            # oppure --ultimi=20
```

Tasti: `Spazio`/`Invio` estrae, `F11` schermo intero, `Esc` esce dallo schermo intero.

## Licenza

Apache License 2.0

## Download

Nelle [release](https://github.com/eolivelli/tombolone/releases) ci sono:

- `tombolone-X.Y.Z.exe`: eseguibile per Windows (serve Java 21 installato, ad esempio [Temurin](https://adoptium.net/it/temurin/releases/?version=21))
- `tombolone-X.Y.Z.jar`: per qualsiasi sistema, si avvia con `java -jar`

Per pubblicare una nuova release basta creare un tag `vX.Y.Z` e fare push.
