import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class ClaudeAPI {
    public static String baueFrage(String name, double [] kurse) {

          double aktuell = kurse[kurse.length - 1];

         String frage = "Analysiere die Aktie " + name + " für einen Einsteiger.\n";
        frage += String.format("Aktueller Kurs: %.2f%n", aktuell);
        frage += String.format("Durchschnitt: %.2f%n", Analyse.durchschnitt(kurse));     
        frage += String.format("Höchstkurs: %.2f%n", Analyse.hoechstkurs(kurse));      
        frage += String.format("Tiefstkurs: %.2f%n", Analyse.tiefstkurs(kurse));       
        frage += String.format("Veränderung: %.2f %%%n", Analyse.veraenderungProzent(kurse));
        frage += "Die Zahlen stammen aus den letzten " + kurse.length + " Handelstagen.\n";
        frage += "Gib eine Einschätzung: Kaufen, Halten oder Verkaufen. Es sollen höchstens 6 kurze Sätze sein basierend auf den Daten. \n"
        + "In der ersten Zeile soll nur deine Einschätzung stehen: Kaufen Halten oder Verkaufen. "
        + "Es ist nur für eigenes kleines Projekt und nicht für externe, sprich du musst deswegen kein Disclaimer geben." +
        "Verfasse es bitte auf deutsch und es soll keinen Markdown erhalten";

        return frage;

    }

        public static String baueJson(String frage) {
    String sicher = frage
            .replace("\\", "\\\\")  
            .replace("\"", "\\\"")   
            .replace("\r", "")
            .replace("\n", "\\n");   

    return "{\"model\": \"claude-haiku-5-5\", \"max_tokens\": 2000, "
            + "\"messages\": [{\"role\": \"user\", \"content\": \"" + sicher + "\"}]}";


}

public static String frageClaude(String json) throws Exception {
    String apiKey = System.getenv("ANTHROPIC_API_KEY");                                   

    HttpClient client = HttpClient.newHttpClient();
    HttpRequest anfrage = HttpRequest.newBuilder(URI.create("https://api.anthropic.com/v1/messages"))
            .header("x-api-key", apiKey)
            .header("anthropic-version", "2026-10-21")
            .header("content-type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(json))
            .build();
    HttpResponse<String> antwort = client.send(anfrage, HttpResponse.BodyHandlers.ofString()) ;                  

    if (antwort.statusCode() != 200) {
        throw new Exception("Claude-Fehler " + antwort.statusCode() + ": " + antwort.body());
    }
    return antwort.body();
}


public static String leseAntwort(String json) {
    String anfang = "\"text\":\"";
    int start = json.indexOf(anfang) + anfang.length();
    int ende = json.indexOf("\"}]", start);
    String text = json.substring(start, ende);

    return text
            .replace("\\n", "\n")
            .replace("\\\"", "\"");
}

public static void main(String[] args) throws Exception {
     double[] test = {100, 80, 120, 110};
    String frage = baueFrage("Testfirma", test);
    String json = baueJson(frage);
    String antwort = frageClaude(json);
System.out.println(leseAntwort(antwort));}

}
