package se.progjava30.contactbook.storage;

import se.progjava30.contactbook.model.Contact;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Sparar och läser in kontakter från en textfil.
 *
 * Varje kontakt sparas på en egen rad med fälten åtskilda av semikolon:
 *     Anna Andersson;anna@exempel.se;070-123 45 67
 *
 * Filen skrivs i UTF-8 så att å, ä och ö fungerar.
 *
 * Det som står i filen kontrolleras lika noga som det användaren skriver:
 * varje rad görs om till en Contact, och konstruktorn kör samma validering
 * som när en kontakt skapas från menyn. Ogiltiga rader hoppas över, och
 * för varje sådan rad sparas ett felmeddelande som programmet kan visa.
 */
public class ContactFileStorage {

    private final Path file;

    /** Felmeddelanden från den senaste inläsningen, ett per ogiltig rad. */
    private final List<String> loadErrors = new ArrayList<>();

    public ContactFileStorage(Path file) {
        this.file = file;
    }

    public Path getFile() {
        return file;
    }

    /**
     * Returnerar felen från den senaste inläsningen, till exempel
     * "Rad 3: Ogiltig e-postadress. Exempel: anna@exempel.se".
     * Listan är tom om alla rader var giltiga.
     */
    public List<String> getLoadErrors() {
        return Collections.unmodifiableList(loadErrors);
    }

    /**
     * Läser in alla giltiga kontakter från filen.
     * Finns ingen fil ännu (första körningen) returneras en tom lista.
     * Tomma rader ignoreras. Ogiltiga rader hoppas över och registreras i
     * getLoadErrors(), så att en enda trasig rad inte gör att alla kontakter går förlorade.
     *
     * @throws IOException om filen finns men inte går att läsa
     */
    public List<Contact> load() throws IOException {
        List<Contact> loaded = new ArrayList<>();
        loadErrors.clear();

        if (!Files.exists(file)) {
            return loaded;
        }

        // Kastar MalformedInputException (en sorts IOException) om filen inte är sparad som UTF-8.
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (i == 0) {
                line = removeByteOrderMark(line);
            }
            if (line.isBlank()) {
                continue;
            }
            try {
                loaded.add(Contact.fromFileLine(line));
            } catch (IllegalArgumentException e) {
                // Radnummer räknas från 1, som i en texteditor.
                loadErrors.add("Rad " + (i + 1) + ": " + e.getMessage() + "  ->  \"" + showHiddenCharacters(line) + "\"");
            }
        }
        return loaded;
    }

    /**
     * Tar bort en BOM (Byte Order Mark) i början av filen. Det är ett osynligt tecken
     * som vissa Windows-program lägger först i UTF-8-filer. Det är tillåtet i en
     * UTF-8-fil, men skulle annars hamna i första kontaktens namn.
     */
    private static String removeByteOrderMark(String line) {
        return line.startsWith("\uFEFF") ? line.substring(1) : line;
    }

    /**
     * Gör osynliga tecken synliga i felmeddelanden, till exempel tabb eller
     * kontrolltecken som kan ha kommit med när filen redigerats för hand.
     * Ett sådant tecken visas som sin teckenkod, till exempel [U+0009] för tabb.
     */
    private static String showHiddenCharacters(String line) {
        StringBuilder result = new StringBuilder();
        for (char c : line.toCharArray()) {
            if (Character.isISOControl(c) || Character.getType(c) == Character.FORMAT) {
                result.append(String.format("[U+%04X]", (int) c));
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    /**
     * Skriver alla kontakter till filen och ersätter det som fanns där tidigare.
     *
     * @throws IOException om filen inte går att skriva
     */
    public void save(List<Contact> contacts) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Contact contact : contacts) {
            lines.add(contact.toFileLine());
        }
        Files.write(file, lines, StandardCharsets.UTF_8);
    }
}
