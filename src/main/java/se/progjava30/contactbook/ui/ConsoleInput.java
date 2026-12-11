package se.progjava30.contactbook.ui;

import java.util.Scanner;

/**
 * Samlar all inläsning från tangentbordet på ett ställe.
 *
 * Genom att menyn bara använder de här metoderna behöver felhanteringen
 * för inmatning (till exempel text där en siffra förväntas) bara skrivas en gång.
 */
public class ConsoleInput {

    private final Scanner scanner = new Scanner(System.in);

    /**
     * Visar en ledtext och läser en hel rad.
     *
     * @throws InputClosedException om inmatningen tar slut (till exempel Ctrl+D / Ctrl+Z)
     */
    public String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            throw new InputClosedException();
        }
        return scanner.nextLine().trim();
    }

    /**
     * Läser ett heltal. Frågar om och om igen tills användaren skriver ett giltigt tal,
     * så att text, tomma rader eller decimaltal inte får programmet att krascha.
     */
    public int readInt(String prompt) {
        while (true) {
            String input = readLine(prompt);
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("\"" + input + "\" är inte en siffra. Försök igen.");
            }
        }
    }

    /** Ställer en ja/nej-fråga. Endast "j" eller "ja" räknas som ja. */
    public boolean confirm(String question) {
        String answer = readLine(question + " (j/n): ");
        return answer.equalsIgnoreCase("j") || answer.equalsIgnoreCase("ja");
    }

    /**
     * Signalerar att det inte finns mer inmatning att läsa.
     * Menyn fångar den och avslutar programmet på ett snyggt sätt.
     */
    public static class InputClosedException extends RuntimeException {
        public InputClosedException() {
            super("Inmatningen stängdes.");
        }
    }
}
