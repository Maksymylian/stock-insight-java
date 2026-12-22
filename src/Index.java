package src;
import java.util.Scanner;


public class Index {
    public static void main(String[] args) {
        Main Startseite = new Main(); //Erstmal das Objekt erstellen für die Methodend
        Startseite.listederAktien();  // Alle passenden Firmen auflisten

        Scanner einlesen = new Scanner(System.in);
        
        System.out.println("Wählen sie eine Aktie aus");
        String gewuenschteAktie = einlesen.nextLine();

        String boersenkürzel =  Startseite.auswahlAktienRichtig(gewuenschteAktie);

        
        





    }
}
