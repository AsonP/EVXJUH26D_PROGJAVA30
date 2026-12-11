# Kontaktbok (progjava30)

En kontaktbok som körs i terminalen. Kontakterna sparas i `contacts.csv` i mappen programmet startas från.

## Struktur

```
src/se/progjava30/contactbook/
├── Main.java                     Minimal main, startar menyn
├── model/Contact.java            En kontakt: private fält, konstruktor, getters, setters, validering
├── service/ContactBook.java      Kontaktlistan (ArrayList): lägg till, hämta, ta bort
├── storage/ContactFileStorage.java   Spara/läsa kontakter från fil
└── ui/
    ├── ConsoleInput.java         All inläsning från tangentbordet + felhantering
    └── ContactBookMenu.java      Menyn och dialogen med användaren
```

## Kör

I IntelliJ: markera `src` som Sources Root och kör `Main`.

I terminalen:
```
javac -d out $(find src -name "*.java")
java -cp out se.progjava30.contactbook.Main
```
