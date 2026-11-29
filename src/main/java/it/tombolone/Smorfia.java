package it.tombolone;

/**
 * La Smorfia napoletana: per ogni numero il nome in napoletano e in italiano.
 * Alcune voci tradizionali sono state sostituite con versioni adatte ai bambini.
 */
public final class Smorfia {

    public record Voce(String napoletano, String italiano) {}

    private static final Voce[] VOCI = {
        null,
        new Voce("L'Italia", "L'Italia"),
        new Voce("'A piccerella", "La bambina"),
        new Voce("'A jatta", "La gatta"),
        new Voce("'O puorco", "Il maiale"),
        new Voce("'A mano", "La mano"),
        new Voce("Chella ca guarda 'nterra", "Quella che guarda a terra"),
        new Voce("'O vasetto", "Il vasetto"),
        new Voce("'A Maronna", "La Madonna"),
        new Voce("'A figliata", "I figli"),
        new Voce("'E fasule", "I fagioli"),
        new Voce("'E suricille", "I topolini"),
        new Voce("'O surdato", "Il soldato"),
        new Voce("Sant'Antonio", "Sant'Antonio"),
        new Voce("'O 'mbriaco", "L'ubriaco"),
        new Voce("'O guaglione", "Il ragazzo"),
        new Voce("'O culo", "Il sedere"),
        new Voce("'A disgrazia", "La disgrazia"),
        new Voce("'O sanghe", "Il sangue"),
        new Voce("'A resata", "La risata"),
        new Voce("'A festa", "La festa"),
        new Voce("'A ballerina", "La ballerina"),
        new Voce("'O pazzo", "Il pazzo"),
        new Voce("'O scemo", "Lo scemo"),
        new Voce("'E gguardie", "Le guardie"),
        new Voce("Natale", "Natale"),
        new Voce("Nanninella", "La piccola Anna"),
        new Voce("'O cantero", "Il vaso da notte"),
        new Voce("'A nutrice", "La balia"),
        new Voce("'O pate d''e criature", "Il papà dei bambini"),
        new Voce("'O tenente", "Il tenente"),
        new Voce("'O padrone 'e casa", "Il padrone di casa"),
        new Voce("'O capitone", "Il capitone"),
        new Voce("Ll'anne 'e Cristo", "Gli anni di Cristo"),
        new Voce("'A capa", "La testa"),
        new Voce("L'aucelluzzo", "L'uccellino"),
        new Voce("'E castagnelle", "Le nacchere"),
        new Voce("'O monaco", "Il frate"),
        new Voce("'E mazzate", "Le botte"),
        new Voce("'A funa", "La corda"),
        new Voce("'A noia", "La noia"),
        new Voce("'O curtiello", "Il coltello"),
        new Voce("'O ccafè", "Il caffè"),
        new Voce("'A femmena 'ncopp' 'o balcone", "La donna al balcone"),
        new Voce("'E ccancelle", "La prigione"),
        new Voce("'O vino bbuono", "Il vino buono"),
        new Voce("'E denare", "I soldi"),
        new Voce("'O muorto", "Il morto"),
        new Voce("'O muorto che parla", "Il morto che parla"),
        new Voce("'O piezzo 'e carne", "Il pezzo di carne"),
        new Voce("'O ppane", "Il pane"),
        new Voce("'O ciardino", "Il giardino"),
        new Voce("'A mamma", "La mamma"),
        new Voce("'O viecchio", "Il vecchio"),
        new Voce("'O cappiello", "Il cappello"),
        new Voce("'A museca", "La musica"),
        new Voce("'A caruta", "La caduta"),
        new Voce("'O scartellato", "Il gobbo"),
        new Voce("'O paccotto", "Il pacco"),
        new Voce("'E pile", "I peli"),
        new Voce("Se lamenta", "Si lamenta"),
        new Voce("'O cacciatore", "Il cacciatore"),
        new Voce("'O brigante", "Il brigante"),
        new Voce("'A sposa", "La sposa"),
        new Voce("'A sciammeria", "La giacca"),
        new Voce("'O chianto", "Il pianto"),
        new Voce("'E ddoje zetelle", "Le due zitelle"),
        new Voce("'O totaro dint' 'a chitarra", "Il totano nella chitarra"),
        new Voce("'A zuppa cotta", "La zuppa cotta"),
        new Voce("Sott' e 'ncoppa", "Sottosopra"),
        new Voce("'O palazzo", "Il palazzo"),
        new Voce("L'ommo cattivo", "L'uomo cattivo"),
        new Voce("'A maraviglia", "La meraviglia"),
        new Voce("'O spitale", "L'ospedale"),
        new Voce("'A rotta", "La grotta"),
        new Voce("Pullecenella", "Pulcinella"),
        new Voce("'A funtana", "La fontana"),
        new Voce("'E diavule", "I diavoli"),
        new Voce("'A bella figliola", "La bella ragazza"),
        new Voce("'O mariuolo", "Il ladro"),
        new Voce("'A vocca", "La bocca"),
        new Voce("'E sciure", "I fiori"),
        new Voce("'A tavula 'mbandita", "La tavola imbandita"),
        new Voce("'O maletiempo", "Il maltempo"),
        new Voce("'A cchiesa", "La chiesa"),
        new Voce("Ll'aneme 'o priatorio", "Le anime del purgatorio"),
        new Voce("'A puteca", "Il negozio"),
        new Voce("'E perucchie", "I pidocchi"),
        new Voce("'E casecavalle", "I caciocavalli"),
        new Voce("'A vecchia", "La vecchia"),
        new Voce("'A paura", "La paura"),
    };

    private Smorfia() {}

    public static Voce voce(int numero) {
        if (numero < 1 || numero > 90) {
            throw new IllegalArgumentException("Numero non valido: " + numero);
        }
        return VOCI[numero];
    }
}
