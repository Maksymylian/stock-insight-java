package src;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class BoersenApi {
  public static void main(String[] args) throws Exception{
        ladeText();
        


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

public static String ladeText() throws Exception {
    Main neueInstanz = new Main();
 
String aktienwerte =  baueUrlString( neueInstanz.auswahlAktienRichtig("Coca-Cola"), "TIME_SERIES_DAILY");


HttpClient client = HttpClient.newHttpClient();
HttpRequest anfrage = HttpRequest.newBuilder(URI.create(aktienwerte)).build();
HttpResponse<String> antwort = client.send(anfrage, HttpResponse.BodyHandlers.ofString());
System.out.println(antwort.body());
return antwort.body();

    
}
  
} 


