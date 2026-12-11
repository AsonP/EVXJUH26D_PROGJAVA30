package se.progjava30.contactbook.ui;

import se.progjava30.contactbook.model.Contact;
import se.progjava30.contactbook.model.ContactBook;
import se.progjava30.contactbook.storage.ContactFileStorage;

import java.io.IOException;
import java.nio.charset.CharacterCodingException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.function.UnaryOperator;

/**
 * Terminalmenyn. Visar valen, tar emot användarens val och anropar
 * rätt metod. Menyn visas igen efter varje val tills användaren avslutar.
 *
 * Klassen sköter bara dialogen med användaren. Själva datat hanteras av
 * ContactBook och sparandet av ContactFileStorage.
 */
public class ContactBookMenu {

    /** Filen som kontakterna sparas i, i den mapp programmet startas från. */
    private static final Path SAVE_FILE = Path.of("contacts.csv");

    // Menyval som konstanter, så att siffrorna inte står utspridda i koden.
    private static final int ADD = 1;
    private static final int LIST_ALL = 2;
    private static final int SHOW_ONE = 3;
    private static final int EDIT = 4;
    private static final int DELETE = 5;
    private static final int EXIT = 0;

    private final ContactBook contactBook = new ContactBook();
    private final ContactFileStorage storage = new ContactFileStorage(SAVE_FILE);
    private final ConsoleInput input = new ConsoleInput();

    /**
     * Sätts till false om sparfilen finns men inte gick att läsa.
     * Då sparar programmet inget under den här körningen, så att filen inte
     * skrivs över och de kontakter som står i den inte går förlorade.
     */
    private boolean savingAllowed = true;

    /** Startar programmet: läser in sparade kontakter och kör menyn tills användaren avslutar. */
    public void run() {
        System.out.println("=== Kontaktbok ===");
        loadContacts();

        try {
            boolean running = true;
            while (running) {
                printMenu();
                running = handleChoice(input.readInt("Ditt val: "));
            }
        } catch (ConsoleInput.InputClosedException e) {
            // Inmatningen tog slut (till exempel Ctrl+D). Avsluta lugnt i stället för att krascha.
            System.out.println();
        }
        System.out.println("Hej då!");
    }

    private void printMenu() {
        System.out.println();
        System.out.println("--- Meny ---");
        System.out.println(ADD + ". Lägg till kontakt");
        System.out.println(LIST_ALL + ". Visa alla kontakter");
        System.out.println(SHOW_ONE + ". Visa en kontakt");
        System.out.println(EDIT + ". Ändra en kontakt");
        System.out.println(DELETE + ". Ta bort en kontakt");
        System.out.println(EXIT + ". Avsluta");
    }

    /**
     * Utför det valda menyalternativet.
     *
     * @return false om användaren valde att avsluta, annars true
     */
    private boolean handleChoice(int choice) {
        switch (choice) {
            case ADD -> addContact();
            case LIST_ALL -> listContacts();
            case SHOW_ONE -> showContact();
            case EDIT -> editContact();
            case DELETE -> deleteContact();
            case EXIT -> {
                return false;
            }
            default -> System.out.println("Okänt val: " + choice + ". Välj en siffra från menyn.");
        }
        return true;
    }

    // ---------- Menyalternativen ----------

    private void addContact() {
        System.out.println("\n-- Ny kontakt --");
        String name = readValidValue("Namn: ", Contact::validateName);
        String email = readValidValue("E-post: ", Contact::validateEmail);
        String phone = readValidValue("Telefon: ", Contact::validatePhone);

        contactBook.add(new Contact(name, email, phone));
        System.out.println("Kontakten " + name + " lades till.");
        saveContacts();
    }

    private void listContacts() {
        if (printEmptyMessageIfNeeded()) {
            return;
        }
        System.out.println("\n-- Alla kontakter (" + contactBook.size() + " st) --");
        List<Contact> all = contactBook.getAll();
        for (int i = 0; i < all.size(); i++) {
            System.out.println((i + 1) + ". " + all.get(i));
        }
    }

    private void showContact() {
        selectContact("visa").ifPresent(contact -> {
            System.out.println();
            System.out.println(contact.toDetailedString());
        });
    }

    /**
     * Låter användaren ändra en kontakt fält för fält.
     * Trycker man bara Enter behålls det nuvarande värdet.
     */
    private void editContact() {
        Optional<Contact> selected = selectContact("ändra");
        if (selected.isEmpty()) {
            return;
        }
        Contact contact = selected.get();
        System.out.println("Tryck Enter för att behålla nuvarande värde.");

        contact.setName(readValidValueOrKeep("Namn", contact.getName(), Contact::validateName));
        contact.setEmail(readValidValueOrKeep("E-post", contact.getEmail(), Contact::validateEmail));
        contact.setPhone(readValidValueOrKeep("Telefon", contact.getPhone(), Contact::validatePhone));

        System.out.println("Kontakten uppdaterades:");
        System.out.println(contact.toDetailedString());
        saveContacts();
    }

    private void deleteContact() {
        if (printEmptyMessageIfNeeded()) {
            return;
        }
        listContacts();
        int number = input.readInt("Nummer på kontakten att ta bort (0 = avbryt): ");
        if (number == 0) {
            return;
        }
        Optional<Contact> contact = contactBook.findByNumber(number);
        if (contact.isEmpty()) {
            printNotFound(number);
            return;
        }
        if (!input.confirm("Vill du verkligen ta bort " + contact.get().getName() + "?")) {
            System.out.println("Inget togs bort.");
            return;
        }
        contactBook.removeByNumber(number);
        System.out.println(contact.get().getName() + " togs bort.");
        saveContacts();
    }

    // ---------- Gemensamma hjälpmetoder ----------

    /**
     * Visar listan och låter användaren välja en kontakt via dess nummer.
     * Används av både "visa" och "ändra" så att samma kod inte skrivs två gånger.
     *
     * @param action vad som ska göras, används i ledtexten (till exempel "visa")
     * @return vald kontakt, eller Optional.empty() om listan är tom, användaren avbröt
     *         eller numret inte finns
     */
    private Optional<Contact> selectContact(String action) {
        if (printEmptyMessageIfNeeded()) {
            return Optional.empty();
        }
        listContacts();
        int number = input.readInt("Nummer på kontakten att " + action + " (0 = avbryt): ");
        if (number == 0) {
            return Optional.empty();
        }
        Optional<Contact> contact = contactBook.findByNumber(number);
        if (contact.isEmpty()) {
            printNotFound(number);
        }
        return contact;
    }

    /**
     * Frågar efter ett värde tills det godkänns av valideringsmetoden.
     * Felmeddelandet från valideringen visas för användaren vid varje misslyckat försök.
     *
     * @param validator en av valideringsmetoderna i Contact, till exempel Contact::validateName
     */
    private String readValidValue(String prompt, UnaryOperator<String> validator) {
        while (true) {
            try {
                return validator.apply(input.readLine(prompt));
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    /**
     * Som readValidValue, men en tom rad betyder "behåll nuvarande värde".
     * Används när en kontakt ändras.
     */
    private String readValidValueOrKeep(String label, String currentValue, UnaryOperator<String> validator) {
        return readValidValue(label + " [" + currentValue + "]: ",
                value -> value.isBlank() ? currentValue : validator.apply(value));
    }

    /**
     * Skriver ut ett meddelande om kontaktlistan är tom.
     *
     * @return true om listan var tom (anroparen ska då avbryta), annars false
     */
    private boolean printEmptyMessageIfNeeded() {
        if (contactBook.isEmpty()) {
            System.out.println("Kontaktboken är tom. Välj " + ADD + " för att lägga till en kontakt.");
            return true;
        }
        return false;
    }

    private void printNotFound(int number) {
        System.out.println("Det finns ingen kontakt med nummer " + number
                + ". Välj ett nummer mellan 1 och " + contactBook.size() + ".");
    }

    // ---------- Fil ----------

    /** Läser in sparade kontakter vid start. Om det misslyckas startar programmet med en tom bok. */
    private void loadContacts() {
        try {
            contactBook.addAll(storage.load());
            System.out.println(contactBook.size() + " kontakt(er) lästes in från " + storage.getFile() + ".");
            printLoadErrors();
        } catch (CharacterCodingException e) {
            // Filen innehåller tecken som inte är giltig UTF-8, oftast för att den
            // sparats som "ANSI" i Anteckningar. Fångas före IOException eftersom den är mer specifik.
            savingAllowed = false;
            System.out.println("Fel: " + storage.getFile() + " är inte sparad med teckenkodningen UTF-8.");
            System.out.println("Öppna filen i en texteditor och spara den som UTF-8, och starta sedan programmet igen.");
            printSavingBlocked();
        } catch (IOException e) {
            savingAllowed = false;
            System.out.println("Fel: kunde inte läsa " + storage.getFile() + ": " + e.getMessage());
            printSavingBlocked();
        }
    }

    private void printSavingBlocked() {
        System.out.println("Programmet startar med en tom kontaktbok och sparar inga ändringar,");
        System.out.println("så att kontakterna i filen inte skrivs över.");
    }

    /**
     * Visar vilka rader i sparfilen som inte var giltiga och varför.
     * Användaren varnas också för att raderna försvinner vid nästa sparning,
     * eftersom filen då skrivs om med bara de giltiga kontakterna.
     */
    private void printLoadErrors() {
        List<String> errors = storage.getLoadErrors();
        if (errors.isEmpty()) {
            return;
        }
        System.out.println();
        System.out.println("Varning: " + errors.size() + " rad(er) i " + storage.getFile()
                + " är ogiltiga och lästes inte in:");
        for (String error : errors) {
            System.out.println("  " + error);
        }
        System.out.println("Raderna tas bort ur filen nästa gång du lägger till, ändrar eller tar bort en kontakt.");
        System.out.println("Vill du rädda dem: avsluta nu, rätta filen i en texteditor och starta igen.");
    }

    /**
     * Sparar alla kontakter direkt efter varje ändring, så att inget går förlorat
     * om programmet stängs på annat sätt än via menyn.
     */
    private void saveContacts() {
        if (!savingAllowed) {
            System.out.println("Obs: ändringen sparas inte, eftersom " + storage.getFile()
                    + " inte gick att läsa vid start.");
            return;
        }
        try {
            storage.save(contactBook.getAll());
        } catch (IOException e) {
            System.out.println("Varning: kunde inte spara till " + storage.getFile() + ": " + e.getMessage());
        }
    }
}
