

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class BoersenApi {
  public static void main(String[] args) throws Exception{
      Main neueInstanz = new Main();
        String symbol = neueInstanz.auswahlAktienRichtig("Coca-Cola");
        String url = baueUrlString(symbol, "TIME_SERIES_DAILY");
        String csv = ladeText(url);
        double[] kurse = leseKurse(csv);

        System.out.println("Anzahl:   " + kurse.length);
        System.out.println("Ältester: " + kurse[0]);
        System.out.println("Neuester: " + kurse[kurse.length - 1]);  
        


    }

    


public static String baueUrlString(String symbol, String funktion){

    String apiKey = System.getenv("ALPHAVANTAGE_API_KEY");


    String fertigeURL = "https://www.alphavantage.co/query"
            + "?function=" + funktion
            + "&symbol=" + symbol
            + "&datatype=csv"
            + "&apikey=" + apiKey;
    return fertigeURL;
}

public static String ladeText(String url) throws Exception {
    HttpClient client = HttpClient.newHttpClient();
    HttpRequest anfrage = HttpRequest.newBuilder(URI.create(url)).build();
    HttpResponse<String> antwort = client.send(anfrage, HttpResponse.BodyHandlers.ofString());
    return antwort.body();
}


 public static double[] leseKurse(String csv) {
        if (!csv.startsWith("timestamp")) {
            throw new IllegalArgumentException("Keine Kursdaten: " + csv);
        }

        String[] zeilen = csv.split("\\R");
        double[] kurse = new double[zeilen.length - 1];

        for (int i = 1; i < zeilen.length; i++) {
            String[] teile = zeilen[i].split(",");
            double schlusskurs = Double.parseDouble(teile[4]);
            kurse[kurse.length - i] = schlusskurs;
        }
        return kurse; } 

    }
