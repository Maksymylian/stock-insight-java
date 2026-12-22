package src;
import java.util.HashMap;
public class Main {
        HashMap<String, String> auswahlAktienHashMap = new HashMap<>();
         
 public static void main(String[] args) {
    
    
    
 }

 public  String auswahlAktienRichtig( String ausgewaehlte_aktie) {

       
        auswahlAktienHashMap.put("SAP", "SAP.DEX");
         auswahlAktienHashMap.put("Siemens", "SIE.DEX");
          auswahlAktienHashMap.put("BMW", "BMW.DEX");
           auswahlAktienHashMap.put("Apple", "AAPL");
            auswahlAktienHashMap.put("Microsoft", "MSFT");
             auswahlAktienHashMap.put("Nvidia", "NVDA");
              auswahlAktienHashMap.put("Coca-Cola", "KO");
               auswahlAktienHashMap.put("Anthropic", "ANT");
               
               String ergebnis = auswahlAktienHashMap.get(ausgewaehlte_aktie);
                if(ergebnis.equals(null)) 
                     return "Bitte geben Sie den richtigen Aktiennamen an";

                return ergebnis;
              }

 public void listederAktien(){
       
       for(String aktienname: auswahlAktienHashMap.keySet()){
              System.out.println(aktienname);
              System.out.println("");

       }
       return ;
                     }




               


               


        

        
 
 static String vereinfache(String text) {
                              return text.toLowerCase().replace("-", "").replace(" ", "");
              }





}