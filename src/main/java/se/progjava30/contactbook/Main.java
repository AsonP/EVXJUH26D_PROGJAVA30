package se.progjava30.contactbook;

import se.progjava30.contactbook.ui.ContactBookMenu;

/**
 * Startpunkt för kontaktboken.
 * main hålls medvetet minimal: den skapar bara menyn och startar den.
 * All logik ligger i de andra klasserna.
 */
public class Main {

    public static void main(String[] args) {
        new ContactBookMenu().run();
    }
}
