# Kontaktbok (progjava30)

En kontaktbok som körs i terminalen. Användaren kan lägga till, visa, ändra och ta bort kontakter.
Kontakterna sparas i `contacts.csv` och läses in igen när programmet startar.

## Kör programmet

Projektet är ett Maven-projekt.

1. Öppna mappen där `pom.xml` ligger i IntelliJ.
2. Kör `Main` i paketet `se.progjava30.contactbook`.

Kräver Java 27.

## Struktur

```
src/main/java/se/progjava30/contactbook/
├── Main.java                         Minimal main, startar menyn
├── model/
│   ├── Contact.java                  En kontakt: private fält, konstruktor, getters, setters och validering
│   └── ContactBook.java              Kontaktlistan (ArrayList): lägg till, hämta, ta bort
├── storage/
│   └── ContactFileStorage.java       Sparar och läser kontakter från fil
└── ui/
    ├── ConsoleInput.java             All inläsning från tangentbordet och felhantering av inmatning
    └── ContactBookMenu.java          Menyn och dialogen med användaren
```

## Sparfilen

`contacts.csv` sparas i UTF-8 med en kontakt per rad och semikolon mellan fälten:

```
Anna Andersson;anna@exempel.se;070-123 45 67
```

Varje rad kontrolleras med samma regler som när en kontakt skrivs in i menyn.
Ogiltiga rader hoppas över, och programmet visar vilken rad som är fel och varför.
Om filen inte går att läsa, till exempel för att den inte är sparad som UTF-8,
sparar programmet inga ändringar, så att filen inte skrivs över.

## Regler för inmatning

| Fält | Regel |
|---|---|
| Namn | Högst 50 tecken. Bokstäver, mellanslag, bindestreck, apostrof och punkt. Måste börja med en bokstav. |
| E-post | Högst 100 tecken. Formatet namn@domän.se |
| Telefon | Högst 20 tecken. Siffror, blanksteg, bindestreck och eventuellt + först. |
