package goatcat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Main {
    private static final Logger LOGGER = Logger.getLogger(Main.class.getName().toString());

    public static void main(String[] args) {
        bruteForce();
        fuzz();
    }

    private static Result runGoatCat(String parameter) throws IOException, InterruptedException {
        ProcessBuilder processBuilder = new ProcessBuilder("src/main/resources/osx/goatcat", parameter);
        processBuilder.redirectErrorStream(true);
        Process process = processBuilder.start();

        // Output von goatcat lesen
        BufferedReader br = new BufferedReader(new InputStreamReader(process.getInputStream()));
        StringBuilder output = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) {
            output.append(line).append("\n");
        }

        int exit = process.waitFor();
        return new Result(exit, output.toString());
    }

    private static void writeOutStats(String mode, int success, int notFound, int parsing, long time) {
        String fileName = mode + "-stats-" + new Date().getTime() + ".txt";
        Path path = Path.of("output", fileName);

        try {
            Files.createDirectories(path.getParent());
            Files.writeString(
                    path,
                    "Mode: " + mode + "\n" +
                            "Success: " + success + "\n" +
                            "FileNotFound: " + notFound + "\n" +
                            "ParsingError: " + parsing + "\n" +
                            "Time(ms): " + time);
        } catch (IOException e) {
            LOGGER.severe(e.getMessage());
        }
    }

    private static void bruteForce() {
        System.out.println("Starting brute force...");

        int success = 0;
        int notFound = 0;
        int parsing = 0;

        BruteForce bf = new BruteForce();

        long maxRunTimeMs = 300_000;
        // start timer
        long start = System.currentTimeMillis();

        for (String parameter : bf.generatePaths()) {
            if (System.currentTimeMillis() - start >= maxRunTimeMs)
                break;
            try {
                Result result = runGoatCat(parameter);
                if (result.output.toLowerCase().contains("flag"))
                    success++;
                else if (result.output.toLowerCase().contains("file not found"))
                    notFound++;
                else if (result.output.toLowerCase().contains("parsing error"))
                    parsing++;
            } catch (IOException | InterruptedException e) {
                LOGGER.log(Level.WARNING, "Error while executing goatcat with parameter [{0}]", parameter);
            }
        }

        // stop timer
        long time = System.currentTimeMillis() - start;

        writeOutStats("bruteforce", success, notFound, parsing, time);
    }

    private static void fuzz() {
        System.out.println("Starting grammar fuzzing...");

        int success = 0; 
        int notFound = 0; 
        int parsing = 0;

        Fuzzing fuzzing = new Fuzzing();

        // für 5 Minuten laufen lassen
        long maxRunTimeMs = 300_000;
        long start = System.currentTimeMillis();

        while (System.currentTimeMillis() - start < maxRunTimeMs) {
            String parameter = fuzzing.generate("PATH");
            try {
                Result result = runGoatCat(parameter);
                if (result.output.toLowerCase().contains("flag"))
                    success++;
                else if (result.output.toLowerCase().contains("file not found"))
                    notFound++;
                else if (result.output.toLowerCase().contains("parsing error"))
                    parsing++;
            } catch (IOException | InterruptedException e) {
                LOGGER.log(Level.WARNING, "Error while executing goatcat with parameter [{0}]", parameter);
            }
        }

        writeOutStats("grammar-fuzz", success, notFound, parsing, maxRunTimeMs);
    }

    private static class Result {
        final int exitCode;

        // output for success = FLAG{XXX}
        // output for error =  File not Found Error / Parsing Error
        final String output;

        Result(int exitCode, String output) {
            this.exitCode = exitCode;
            this.output = output;
        }
    }
}