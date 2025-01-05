package Controller;

import java.io.File;

public class DatabaseFileCheck {
    public static void main(String[] args) {
        String dbFilePath = "jdbc:h2:C:/Users/hunt3/OneDrive/Bureau/s7/bdd_projet"; // Remplacez par le bon chemin
        File dbFile = new File(dbFilePath);

        if (dbFile.exists()) {
            System.out.println("Le fichier de la base de données H2 existe : " + dbFile.getAbsolutePath());
        } else {
            System.out.println("Le fichier de la base de données H2 n'existe pas à l'emplacement attendu.");
        }
    }
}