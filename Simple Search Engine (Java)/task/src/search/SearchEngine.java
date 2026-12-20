package search;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SearchEngine {
    HashMap<String, Set<Integer>> wordLinesMap;
    ArrayList<String> lines;

    public SearchEngine(String[] args) {
        lines = getPeopleData(args);
        wordLinesMap = getWordLinesMap(lines);
    }

    public static ArrayList<String> getPeopleData(String[] args) {
        String fileName = "";
        if (args[0].equals("--data")) {
            fileName = args[1];
        }
        File file = new File(fileName);

        ArrayList<String> data = new ArrayList<>();
        try (Scanner sc = new Scanner(file)) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                data.add(line);
            }
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }

        return data;
    }

    public static HashMap<String, Set<Integer>> getWordLinesMap(ArrayList<String> lines) {
        HashMap<String, Set<Integer>> wordLinesMap = new HashMap<>();
        for (int x = 0; x < lines.size(); x++) {
            String[] words = lines.get(x).split(" ");
            for (int i = 0; i < words.length; i++) {
                String word = words[i].toLowerCase(Locale.ROOT);
                Set<Integer> lineIndexes = wordLinesMap.getOrDefault(word, new HashSet<>());
                lineIndexes.add(x);
                wordLinesMap.put(word, lineIndexes);
            }
        }

        return wordLinesMap;
    }

    public void findPerson(Scanner sc) {
        System.out.println("Select a matching strategy: ALL, ANY, NONE");
        String strategy = sc.nextLine().trim();

        System.out.println("\nEnter a name or email to search all suitable people.");
        String[] queryWords = sc.nextLine().trim().toLowerCase(Locale.ROOT).split(" ");

        Set<Integer> resultLineIndexes = switch (strategy) {
            case "ALL" -> searchAll(queryWords);
            case "ANY" -> searchAny(queryWords);
            case "NONE" -> searchNone(queryWords);
            default -> new HashSet<>();
        };

        if (resultLineIndexes.isEmpty()) {
            System.out.println("No matching people found.");
            return;
        }

        System.out.println(resultLineIndexes.size() + " persons found:");
        for (int lineIdx : resultLineIndexes) {
            System.out.println(lines.get(lineIdx));
        }
    }

    public Set<Integer> searchAll(String[] queryWords) {
        Set<Integer> allLineIndexes = searchAny(queryWords);

        Set<Integer> foundLines = new HashSet<>();
        for (int lineIdx : allLineIndexes) {
            boolean lineContainsAll = true;
            for (String word : queryWords) {
                Set<Integer> wordIndexes = wordLinesMap.get(word);
                if (!wordIndexes.contains(lineIdx)) {
                    lineContainsAll = false;
                    break;
                }
            }
            if (lineContainsAll)
                foundLines.add(lineIdx);
        }

        return foundLines;
    }

    public Set<Integer> searchAny(String[] queryWords) {
        Set<Integer> allLineIndexes = new HashSet<>();
        for (String word : queryWords) {
            Set<Integer> wordIndexes = wordLinesMap.get(word);
            if (null != wordIndexes) {
                allLineIndexes.addAll(wordIndexes);
            }
        }

        return allLineIndexes;
    }

    public Set<Integer> searchNone(String[] queryWords) {
        Set<Integer> allLineIndexes = searchAny(queryWords);

        Set<Integer> noneLines = new HashSet<>();
        for (int i = 0; i < lines.size(); i++) {
            if (!allLineIndexes.contains(i))
                noneLines.add(i);
        }

        return noneLines;
    }

    public void printAllPeople() {
        System.out.println("\n=== List of people ===");
        for (String person : lines) {
            System.out.println(person);
        }
    }
}
