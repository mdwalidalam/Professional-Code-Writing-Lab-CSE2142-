// StudentList.java
import java.io.*;
import java.text.*;
import java.util.*;

public class StudentList {

    public static void main(String[] args) {
        // Validate args count
        if (args == null || args.length != 1) {
            System.out.println(Constants.USAGE_MSG);
            return;
        }

        String cmd = args[0];

        try {
            if ("a".equals(cmd)) {
                showAll();
            } else if ("r".equals(cmd)) {
                showRandom();
            } else if (cmd.startsWith("+") && cmd.length() > 1) {
                addName(cmd.substring(1));
            } else if (cmd.startsWith("?") && cmd.length() > 1) {
                searchName(cmd.substring(1));
            } else if ("c".equals(cmd)) {
                countWords();
            } else {
                System.out.println("Invalid argument.");
                System.out.println(Constants.USAGE_MSG);
            }
        } catch (Exception e) {
            // Print a helpful message for debugging (don't suppress completely)
            System.err.println("An error occurred: " + e.getMessage());
        }
    }

    private static List<String> readFirstLineTokens() throws IOException {
        File f = new File(Constants.DATA_FILE);
        if (!f.exists()) {
            // if file doesn't exist create an empty initial file
            try (PrintWriter pw = new PrintWriter(new FileWriter(f))) {
                pw.println();
            }
            return new ArrayList<>();
        }

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line = br.readLine();
            if (line == null) return new ArrayList<>();
            // split by comma and trim each token
            String[] parts = line.split(",");
            List<String> tokens = new ArrayList<>();
            for (String p : parts) {
                String t = p.trim();
                if (!t.isEmpty()) tokens.add(t);
            }
            return tokens;
        }
    }

    private static void showAll() throws IOException {
        System.out.println(Constants.LOADING_MSG);
        List<String> tokens = readFirstLineTokens();
        for (String s : tokens) {
            System.out.println(s);
        }
        System.out.println(Constants.LOADED_MSG);
    }

    private static void showRandom() throws IOException {
        System.out.println(Constants.LOADING_MSG);
        List<String> tokens = readFirstLineTokens();
        if (tokens.isEmpty()) {
            System.out.println("(no entries)");
        } else {
            Random rnd = new Random();
            int idx = rnd.nextInt(tokens.size());
            System.out.println(tokens.get(idx));
        }
        System.out.println(Constants.LOADED_MSG);
    }

    private static void addName(String name) throws IOException {
        System.out.println(Constants.LOADING_MSG);
        // Append name to the first line (comma-separated) and then add "List last updated on ..." on a new line
        File f = new File(Constants.DATA_FILE);
        // read existing first line tokens and rebuild first line to avoid duplicating "List last updated on" when run multiple times
        List<String> tokens = readFirstLineTokens();
        tokens.add(name.trim());

        // Prepare timestamp
        Date now = new Date();
        DateFormat df = new SimpleDateFormat(Constants.DATE_FORMAT_FOR_LOG);
        String stamp = df.format(now);

        // Write back: first line is the CSV, second line is last updated
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(f, false))) {
            bw.write(String.join(", ", tokens));
            bw.newLine();
            bw.write("List last updated on " + stamp);
            bw.newLine();
        }

        System.out.println(Constants.LOADED_MSG);
    }

    private static void searchName(String name) throws IOException {
        System.out.println(Constants.LOADING_MSG);
        List<String> tokens = readFirstLineTokens();
        boolean found = false;
        for (String s : tokens) {
            if (s.equals(name)) { // exact match; change to equalsIgnoreCase if you want case-insensitive
                found = true;
                break;
            }
        }
        if (found) {
            System.out.println("We found it!");
        } else {
            System.out.println("Not found.");
        }
        System.out.println(Constants.LOADED_MSG);
    }

    private static void countWords() throws IOException {
        System.out.println(Constants.LOADING_MSG);
        // Count "words" as the number of comma-separated items on the first line.
        List<String> tokens = readFirstLineTokens();
        int count = tokens.size();
        System.out.println(count + " word(s) found");
        System.out.println(Constants.LOADED_MSG);
    }
}
