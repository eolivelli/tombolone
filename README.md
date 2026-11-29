# Tombolone

Tabellone per la tombola, pensato per essere proiettato in una stanza con bambini.

- Tabellone con i 90 numeri (9 righe da 10, divise nelle 6 cartelle tradizionali)
- Il numero estratto viene mostrato in grande con la sua voce della Smorfia napoletana
- Barra in basso con gli ultimi numeri estratti

## Avvio

Richiede JDK 21 e Maven.

```
mvn package
java -jar target/tombolone-1.0.0.jar            # oppure --ultimi=20
```

Tasti: `Spazio`/`Invio` estrae, `F11` schermo intero, `Esc` esce dallo schermo intero.

## Licenza

Apache License 2.0
