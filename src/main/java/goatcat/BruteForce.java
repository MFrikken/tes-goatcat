package goatcat;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

// erzeugt alle gültigen Pfadkombinationen, die laut gOATcat-Regeln möglich sind
/*
 *  - an absolute path (unix style)
 *  - max depth: 1
 *  - max len(dirname): 2
 *  - max len(filename): 2
 *  - has the file ending: ".txt"
 *  - used characters: y a h 2 j 6 9 l m z p e
*/

public class BruteForce {
    private final String FILE_ENDING = ".txt";
    private final String[] CHARS = new String[] { "y", "a", "h", "2", "j", "6", "9", "l", "m", "z", "p", "e" };

    // generiert alle möglichen Kombinationen von erlaubten Zeichen
    private Set<String> names() {
        Set<String> r = new HashSet<>();
        for (String c1 : CHARS) {
            r.add(c1);
            for (String c2 : CHARS) {
                r.add(c1 + c2);
            }
        }
        return r;
    }

    public ArrayList<String> generatePaths() {
        Set<String> names = names();
        ArrayList<String> paths = new ArrayList<>();

        for (String dir : names) {
            for (String file : names) {
                paths.add("/" + dir + "/" + file + FILE_ENDING);
            }
        }
        return paths;
    }
}
