package Controller.BDD;

import java.io.File;

public class DatabaseFileCheck {
    public static void main(String[] args) {
        String dbFilePath = "jdbc:h2:~/bdd_projet;AUTO_SERVER=TRUE;";
        File dbFile = new File(dbFilePath);

        if (dbFile.exists()) {
            System.out.println("Le fichier de la base de données H2 existe : " + dbFile.getAbsolutePath());
        } else {
            System.out.println("Le fichier de la base de données H2 n'existe pas à l'emplacement attendu.");
        }
    }
}