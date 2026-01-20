package goatcat;

import java.util.List;
import java.util.Map;
import java.util.Random;

// erzeugt beliebig viele, zufällig, gültige Pfadkombinationen, die laut gOATcat-Regeln möglich sind
/*
 *  - an absolute path (unix style)
 *  - max depth: 1
 *  - max len(dirname): 2
 *  - max len(filename): 2
 *  - has the file ending: ".txt"
 *  - used characters: y a h 2 j 6 9 l m z p e
*/

public class Fuzzing {
    private static final Random RNG = new Random();

    private static final Map<String, List<List<String>>> GRAMMAR = Map.of(
            "PATH", List.of(
                    List.of("/", "FILE"),
                    List.of("/", "DIR", "/", "FILE")),
            "DIR", List.of(
                    List.of("NAME")),
            "FILE", List.of(
                    List.of("NAME", ".txt")),
            "NAME", List.of(
                    List.of("CHAR"),
                    List.of("CHAR", "CHAR")),
            "CHAR", List.of(
                    List.of("y"),
                    List.of("a"),
                    List.of("h"),
                    List.of("2"),
                    List.of("j"),
                    List.of("6"),
                    List.of("9"),
                    List.of("l"),
                    List.of("m"),
                    List.of("z"),
                    List.of("p"),
                    List.of("e")));

    public String generate(String symbol) {
        if (!GRAMMAR.containsKey(symbol)) {
            return symbol; 
        }

        List<List<String>> productions = GRAMMAR.get(symbol);
        List<String> production = productions.get(RNG.nextInt(productions.size()));

        StringBuilder result = new StringBuilder();
        for (String s : production) {
            result.append(generate(s));
        }
        return result.toString();
    }
}
