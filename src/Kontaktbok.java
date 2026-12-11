import java.io.IOException;
import java.util.Scanner;
import java.util.ArrayList;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

//run metoden som kör hela programmet//
public class Kontaktbok {
    void main() {

        run();
    }
    //ser till att tomt/ogiltiga svar inte är valid//
    private int readValidation() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            //kommer tillbaka då den skickar -1 ifall inmatning inte är ett valid heltal//
            return -1;
        }
    }

    static class Contact implements Serializable {
        //string delen som lagrar informationen namn, telefon och mail för klassen Contact//
        private String name;
        private String phoneNumber;
        private String mail;

        //this. delen som assignar värderna till rätt fält//
        public Contact(String name, String phoneNumber, String mail) {
            this.name = name;
            this.phoneNumber = phoneNumber;
            this.mail = mail;
        }


        //getters som hämtar och returnerar värderna//
        public String getName() {
            return name;
        }
        public String getPhoneNumber() {
            return phoneNumber;
        }
        public String getMail() {
            return mail;
        }

        //setters delen som tillåter mig att ändra värdet på ett satt värde//
        public void setName(String name) {
            this.name = name;
        }
        public void setPhoneNumber(String phoneNumber) {
            this.phoneNumber = phoneNumber;
        }
        public void setMail(String mail) {
            this.mail = mail;
        }
    }

    //arraylistan som lagrar kontakter//
    private ArrayList<Contact> contacts = new ArrayList<>();
    //scanner delen som läser in inmatning från användare//
    private Scanner scanner;

    //sökväg och namn på json filen där kontakterna lagras//
    Path file = Path.of("contacts.json");
    //gör att koden är läsbar för oss människor//
    Gson gson = new GsonBuilder().setPrettyPrinting().create();

    //sätter igång scanner funktionen för Kontaktbok//
    public Kontaktbok() {
        scanner = new Scanner(System.in);
    }

    //run funktionen som gör att programmet kan köras//
    private void run() {

        //hämtar sparade kontakter när programmet startar igång//
        loadUsers();
        //menyn som visas så länge porgrammet är igång//
        while (true) {
            IO.println("Kontaktbok App");
            IO.println("1 Lägg till kontakt");
            IO.println("2 Ta bort kontakt");
            IO.println("3 Sök kontakt");
            IO.println("4 Visa kontakter");
            IO.println("5 Uppdatera kontakt");
            IO.println("6 Avsluta");
            IO.println("Välj ett alternativ");
            //bekräftar användarens val//
            int option = readValidation();
            //switchar som avgör va för funktion som körs igång baserat på användarens val//
            switch (option) {
                case 1 -> addContact();

                case 2 -> deleteContact();

                case 3 -> searchContact();

                case 4 -> displayContact();

                case 5 -> updateContact();

                case 6 -> {
                    IO.println("Avslutar...");
                    return;
                }
                //det som visas när ett ogiltigt val görs//
                default -> IO.println("Ogiltigt val. Försök igen");

            }
        }
    }
    //lägg till kontakt delen//
    private void addContact() {
        //stringen som lagrar namnet//
        String name;

        while (true) {
            IO.println("Lägg till namn");
            name = scanner.nextLine();

            //validering för namnet, ser till att det minst måste vara 2 bokstäver och bara bokstäven som skrivs//
            if (name.trim().length() >= 2 && name.matches("[A-Za-zÅÄÖåäö ]+")) {
                //det som breakar while loopen när kriterierna möts
                break;
            }
            //det som visas när valideringen inte uppnås//
            IO.println("Namnet måste innehålla minst 2 tecken");
        }
        //string som lagrar telefonnummer//
        String phoneNumber;

        while (true) {
            IO.println("Lägg till telefonnummer");
            phoneNumber = scanner.nextLine();

            //validering av telefonnummer//
            if (phoneNumber.matches("(0[1-9][0-9]{7,11}|\\+[1-9][0-9]{1,14})")) {
                //kollar om telefonnumret redan finns//
                boolean duplicate = false;
                //loopar igenom kontakternas telefonnummer//
                for (int i = 0; i < contacts.size(); i++) {
                    //jämför telefonnummer med telefonnummer som redan finns i kontaktboken//
                    if (contacts.get(i).getPhoneNumber().equals(phoneNumber)) {
                        duplicate = true;
                        //for loopen avslutas när en duplicering har hittats//
                        break;

                    }
                }
                //om den inte hittar ett identiskt telefonnummer så avslutas while loopen//
                if (!duplicate) {
                    break;
                }
                //va som skrivs om en duplicering hittas//
                IO.println("Telefonnumret finns redan!");

            } else {
                //va som skrivs när man inte uppfyller regex//
                IO.println("Ogiltigt telefonnumret");
            }
        }

        //string som lagrar mailen
        String mail;

        while (true) {
            IO.println("Lägg till mail");
            mail = scanner.nextLine();
            //hela denna validerings delen har exakt samma logik som telefon delen//
            if (mail.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

                boolean duplicate = false;

                for (int i = 0; i < contacts.size(); i++) {
                    if (contacts.get(i).getMail().equalsIgnoreCase(mail)) {
                        duplicate = true;
                        break;
                    }
                }

                if (!duplicate) {
                    break;
                }

                IO.println("Mailadressen finns redan!");
            } else {
                IO.println("Ogiltlig mail");

            }

        }

        //kontakten läggs till när alla valideringar har gått igenom//
        contacts.add(new Contact(name, phoneNumber, mail));
        //sparar användaren så den lagras till nästa gång jag sätter igång programmet//
        saveUsers();
        IO.println("Kontakt tillagd");

    }
    //gjorde så att man måste skriva namn och mail när man raderar en kontakt så man tar bort //
    // rätt kontakt om det finns personer med samma namn//
    private void deleteContact() {

        String name;

        //kollar så att det finns kontakter//
        if (contacts.isEmpty()) {
            IO.println("Kontaktboken är tom");
            return;
        }

        while (true) {
            IO.println("Ange namnet på kontakten:");
            name = scanner.nextLine();

            boolean nameFound = false;
            //kollar igenom konaktboken och letar efter namnet som skrivs//
            for (Contact contact : contacts) {
                //hämtar namnen från getname och jämför det med inmatningen//
                if (contact.getName().equalsIgnoreCase(name)) {
                    //om namnet hittas så avslutas for loopen//
                    nameFound = true;
                    break;
                }
            }
            //om namnet hittas avslutas while loopen//
            if (nameFound) {
                break;
            }

            IO.println("Namnet hittades inte. Försök igen.");
        }

        String mail;
        //exakt samma logik som ovan//
        while (true) {
            IO.println("Ange kontaktens mailadress:");
            mail = scanner.nextLine();

            boolean matchFound = false;

            for (Contact contact : contacts) {
                if (contact.getName().equalsIgnoreCase(name) &&
                        contact.getMail().equalsIgnoreCase(mail)) {
                    matchFound = true;
                    break;
                }
            }

            if (matchFound) {
                break;
            }

            IO.println("Fel mailadress. Försök igen.");
        }
        //loopar igenom kontaktboken för att hitta rätt kontakt med namn och email//
        for (int i = 0; i < contacts.size(); i++) {
            if (contacts.get(i).getName().equalsIgnoreCase(name) &&
                    contacts.get(i).getMail().equalsIgnoreCase(mail)) {
                //förintar(tar bort) kontakten från arraylistan//
                contacts.remove(i);
                //sparar den uppdaterade kontaktlistan i JSON//
                saveUsers();
                IO.println("Kontakt borttagen!");
                break;
            }
        }
    }

    private void searchContact() {

        //kollar så att det finns kontakter//
        if (contacts.isEmpty()) {
            IO.println("Kontaktboken är tom");
            return;
        }

        IO.println("Skriv namn");
        String name = scanner.nextLine();

        boolean found = false;

        for (Contact contact : contacts)
            if (contact.getName().equalsIgnoreCase(name)) {
                IO.println("Kontakt funnen");
                IO.println("-----------------");
                IO.println("Namn: " + contact.getName());
                IO.println("Telefon: " + contact.getPhoneNumber());
                IO.println("Mail: " + contact.getMail());
                IO.println("----------------");
                //använder sig av getters för att hämta och skriva ut kontakten man sökt på när den hittats//
                found = true;

            }
        //meddelande som kommer när kontaken ej är funnen//
        if (!found) {
            IO.println("Kontakt ej funnen");

        }
    }

    private void displayContact() {

        if (contacts.isEmpty()) {
            IO.println("Inga kontakter finns");
            return;
        }
        IO.println("Alla kontakter");
        IO.println("-----------");

        for (Contact contact : contacts) {
            IO.println("Namn: " + contact.getName());
            IO.println("Telefon: " + contact.getPhoneNumber());
            IO.println("Mail: " + contact.getMail());
            IO.println("---------------");

        }
    }

    private int chooseIndex(ArrayList<Contact> contacts) {
        while (true) {
            IO.println("Ange numret på kontakten du vill uppdatera:");
            //loopar igenom kontakterna skriver ut dom med nummer//
            for (int i = 0; i < contacts.size(); i++) {
                IO.println((i + 1) + ". " + contacts.get(i).getName());
            }
            //läser in valet//
            int choice = scanner.nextInt();
            scanner.nextLine();
            //kollar så att kontakten finns//
            if (choice >= 1 && choice <= contacts.size()) {
                return choice - 1;
            }

            IO.println("Ogiltigt val. Försök igen.");
        }
    }

    void updateContact() {
        //kollar ifall det är tomt i kontaktboken//
        if (contacts.isEmpty()) {
            IO.println("Kontaktboken är tom");
            return;
        }
        //visar alla kontakter//
        displayContact();
        //låter användaren bestämma vilken kontakt man vill uppdatera//
        int index = chooseIndex(contacts);
        Contact contact = contacts.get(index);
            //lämna fältet tomt om man ej vill ändra på något//
            IO.println("Klicka enter och låt det vara tomt om du vill fältet ska vara som innan");

            IO.println("Ange nytt namn");
            String name = scanner.nextLine();

            if (!name.isBlank()) {
                contact.setName(name);
            }

            IO.println("Ange nytt telefonnummer");
            String phoneNumber = scanner.nextLine();

            if (!phoneNumber.isBlank()) {
                contact.setPhoneNumber(phoneNumber);
            }

            IO.println("Ange ny mailadress");
            String mail = scanner.nextLine();

            if (!mail.isBlank()) {
                contact.setMail(mail);
            }
            //sparar den uppdaterade listan
            saveUsers();
            IO.println("Kontakt uppdaterad");

    }

    void loadUsers(){
        //loadar filer ifall dom existerar//
        if (!Files.exists(file)) {
            return;
        }
        //loadar ifrån JSON texten//
        try {
            String text = Files.readString(file);
            Contact[] array =gson.fromJson(text, Contact[].class);
            //kotrollerar om JSON filen är tom//
            if (array == null) {
                return;
            }
            //loopar igenom arrayen och lägger till kontakterna i listan//
            for (Contact contact : array) {
                contacts.add(contact);
            }
        } catch (IOException e) {
            IO.println("Kan ej läsa fil");
        }

    }

    void saveUsers() {
        //sparar kontakterna som JSON till en fil//
        try {
            Files.writeString(file, gson.toJson(contacts));
            IO.println("Sparade " + contacts.size() + " användare");
        } catch (IOException e) {
            IO.println("Kunde ej spara");
        }
    }
}