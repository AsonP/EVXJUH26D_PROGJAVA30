package se.progjava30.contactbook.model;

/**
 * En kontakt med namn, e-postadress och telefonnummer.
 *
 * Fälten är private och nås via getters och setters.
 * All kontroll av värden sker i validate-metoderna. Setterna använder dem,
 * och konstruktorn anropar setterna. På så sätt finns valideringen bara på ett ställe och en kontakt kan aldrig
 * hamna i ett ogiltigt läge, varken när den skapas eller när den ändras.
 *
 * Klassen är final så att setterna inte kan skrivas över i en subklass
 * (det gör det säkert att anropa dem från konstruktorn).
 */
public final class Contact {

    /** Tecknet som skiljer fälten åt i sparfilen. Valideringen nedan släpper aldrig igenom det i ett värde. */
    public static final String FIELD_SEPARATOR = ";";

    private String name;
    private String email;
    private String phone;

    /**
     * Skapar en ny kontakt.
     *
     * @throws IllegalArgumentException om något av värdena är ogiltigt
     */
    public Contact(String name, String email, String phone) {
        setName(name);
        setEmail(email);
        setPhone(phone);
    }

    // ---------- Getters ----------

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    // ---------- Setters ----------
    // Varje setter skickar värdet genom motsvarande validate-metod nedan.

    public void setName(String name) {
        this.name = validateName(name);
    }

    public void setEmail(String email) {
        this.email = validateEmail(email);
    }

    public void setPhone(String phone) {
        this.phone = validatePhone(phone);
    }

    // ---------- Validering ----------
    // Metoderna är public static så att menyn kan kontrollera ett värde
    // direkt när användaren skriver det, innan någon kontakt finns.
    // Samma metoder används när kontakter läses in från filen, så reglerna
    // gäller lika för det användaren skriver och det som står i filen.
    // Varje metod returnerar det städade värdet eller kastar ett undantag
    // med ett meddelande som kan visas för användaren.

    // Gränser och tillåtna tecken som konstanter, så att reglerna står på ett ställe.
    public static final int NAME_MAX_LENGTH = 50;
    public static final int EMAIL_MAX_LENGTH = 100;
    public static final int PHONE_MAX_LENGTH = 20;

    /** Bokstäver i alla språk (även å, ä, ö, é), mellanslag, bindestreck, apostrof och punkt. Måste börja med en bokstav. */
    private static final String NAME_PATTERN = "\\p{L}[\\p{L} .'-]*";

    /** Tecken före @, tecken efter @, minst en punkt i domänen och en ändelse på minst två bokstäver. */
    private static final String EMAIL_PATTERN = "[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}";

    /** Siffror, blanksteg och bindestreck, eventuellt ett + först. Minst en siffra. */
    private static final String PHONE_PATTERN = "\\+?[0-9 \\-]*[0-9][0-9 \\-]*";

    // Ingen av de tillåtna teckenuppsättningarna innehåller semikolon,
    // så fältavgränsaren i sparfilen kan aldrig hamna i ett värde.

    /**
     * Kontrollerar ett namn, till exempel "Anna-Karin O'Brien".
     *
     * @throws IllegalArgumentException om namnet är ogiltigt
     */
    public static String validateName(String name) {
        return validate(name, "Namn", NAME_MAX_LENGTH, NAME_PATTERN,
                "Namnet innehåller otillåtna tecken. Använd bokstäver, mellanslag, bindestreck, apostrof eller punkt.");
    }

    /**
     * Kontrollerar en e-postadress, till exempel "anna@exempel.se".
     * Det är en rimlighetskontroll av formatet, inte en kontroll av att adressen finns.
     *
     * @throws IllegalArgumentException om adressen är ogiltig
     */
    public static String validateEmail(String email) {
        return validate(email, "E-postadress", EMAIL_MAX_LENGTH, EMAIL_PATTERN,
                "Ogiltig e-postadress. Exempel: anna@exempel.se");
    }

    /**
     * Kontrollerar ett telefonnummer, till exempel "070-123 45 67" eller "+46 70 123 45 67".
     *
     * @throws IllegalArgumentException om numret är ogiltigt
     */
    public static String validatePhone(String phone) {
        return validate(phone, "Telefonnummer", PHONE_MAX_LENGTH, PHONE_PATTERN,
                "Ogiltigt telefonnummer. Använd siffror, blanksteg, bindestreck och eventuellt + först.");
    }

    /**
     * Gemensam kontroll för alla fält (DRY): rensar texten och kontrollerar
     * i tur och ordning att den inte är tom, inte är för lång och bara
     * innehåller tillåtna tecken.
     *
     * @param value         värdet som ska kontrolleras (får vara null)
     * @param label         fältets namn i felmeddelanden, till exempel "Namn"
     * @param maxLength     högsta tillåtna antal tecken
     * @param pattern       reguljärt uttryck som hela värdet måste matcha
     * @param formatMessage meddelandet som visas om värdet har fel format
     * @return det rensade värdet
     * @throws IllegalArgumentException med ett meddelande som beskriver felet
     */
    private static String validate(String value, String label, int maxLength,
                                   String pattern, String formatMessage) {
        String cleaned = (value == null) ? "" : value.trim();
        if (cleaned.isEmpty()) {
            throw new IllegalArgumentException(label + " saknas.");
        }
        if (cleaned.length() > maxLength) {
            throw new IllegalArgumentException(label + " får vara högst " + maxLength
                    + " tecken (nu " + cleaned.length() + ").");
        }
        if (!cleaned.matches(pattern)) {
            throw new IllegalArgumentException(formatMessage);
        }
        return cleaned;
    }

    // ---------- Fil-format ----------

    /** Gör om kontakten till en rad för sparfilen, till exempel "Anna;anna@exempel.se;070-123 45 67". */
    public String toFileLine() {
        return String.join(FIELD_SEPARATOR, name, email, phone);
    }

    /**
     * Skapar en kontakt från en rad i sparfilen.
     *
     * @throws IllegalArgumentException om raden inte har rätt format eller innehåller ogiltiga värden
     */
    public static Contact fromFileLine(String line) {
        String[] parts = line.split(FIELD_SEPARATOR, -1);
        if (parts.length != 3) {
            throw new IllegalArgumentException("Raden har " + parts.length
                    + " fält men ska ha 3 (namn" + FIELD_SEPARATOR + "e-post" + FIELD_SEPARATOR + "telefon).");
        }
        return new Contact(parts[0], parts[1], parts[2]);
    }

    // ---------- Utskrift ----------

    /** Kort beskrivning på en rad, används i listan över alla kontakter. */
    @Override
    public String toString() {
        return name + " (" + email + ", " + phone + ")";
    }

    /** Alla detaljer på varsin rad, används när en enskild kontakt visas. */
    public String toDetailedString() {
        return "Namn:     " + name + System.lineSeparator()
             + "E-post:   " + email + System.lineSeparator()
             + "Telefon:  " + phone;
    }
}
