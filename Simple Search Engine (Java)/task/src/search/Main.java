package search;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        SearchEngine searchEngine = new SearchEngine(args);

        boolean isProgramOn = true;
        while (isProgramOn) {
            System.out.println("""
                    \n=== Menu ===
                    1. Find a person
                    2. Print all people
                    0. Exit""");

            String option = sc.nextLine().trim();
            switch (option) {
                case "0":
                    System.out.println("\nBye!");
                    isProgramOn = false;
                    break;
                case "1":
                    searchEngine.findPerson(sc);
                    break;
                case "2":
                    searchEngine.printAllPeople();
                    break;
                default:
                    System.out.println("\nIncorrect option! Try again.\n");
                    break;
            }
        }
    }
}
