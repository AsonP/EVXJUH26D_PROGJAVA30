package se.progjava30.contactbook.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Själva kontaktboken: håller kontakterna i en ArrayList och erbjuder
 * metoder för att lägga till, hämta och ta bort.
 *
 * Klassen vet ingenting om terminalen eller om filer. Det gör att samma
 * logik skulle kunna användas av ett grafiskt gränssnitt eller i tester.
 *
 * Kontakter numreras för användaren från 1 och uppåt, medan listan internt
 * börjar på 0. Omräkningen sker bara här, så att resten av programmet slipper tänka på det.
 */
public class ContactBook {

    private final List<Contact> contacts = new ArrayList<>();

    /** Lägger till en kontakt sist i listan. */
    public void add(Contact contact) {
        contacts.add(contact);
    }

    /** Lägger till flera kontakter på en gång, till exempel de som lästs in från fil. */
    public void addAll(List<Contact> newContacts) {
        contacts.addAll(newContacts);
    }

    /** Returnerar en skrivskyddad vy av alla kontakter (anroparen kan inte ändra listan direkt). */
    public List<Contact> getAll() {
        return Collections.unmodifiableList(contacts);
    }

    public boolean isEmpty() {
        return contacts.isEmpty();
    }

    public int size() {
        return contacts.size();
    }

    /**
     * Hämtar kontakten med ett visst nummer (1, 2, 3 ...).
     *
     * @return kontakten, eller Optional.empty() om numret inte finns
     */
    public Optional<Contact> findByNumber(int number) {
        if (!isValidNumber(number)) {
            return Optional.empty();
        }
        return Optional.of(contacts.get(number - 1));
    }

    /**
     * Tar bort kontakten med ett visst nummer.
     *
     * @return den borttagna kontakten, eller Optional.empty() om numret inte finns
     */
    public Optional<Contact> removeByNumber(int number) {
        if (!isValidNumber(number)) {
            return Optional.empty();
        }
        return Optional.of(contacts.remove(number - 1));
    }

    /** Gemensam kontroll för hämta och ta bort, så att den inte behöver skrivas två gånger. */
    private boolean isValidNumber(int number) {
        return number >= 1 && number <= contacts.size();
    }
}
