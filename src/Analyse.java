public class Analyse {

    public static double durchschnitt(double[] kurse) {
        double summe = 0;
        for (double kurs : kurse) {
            summe += kurs;
        }
        return summe / kurse.length;
    }

    public static double hoechstkurs(double[] kurse) {
        double hoechster = kurse[0];
        for (double kurs : kurse) {
            if (kurs > hoechster) {
                hoechster = kurs;
            }
        }
        return hoechster;
    }

    public static double tiefstkurs(double[] kurse) {
        double kleinster = kurse[0];
        for (double kurs : kurse) {
            if (kurs < kleinster) {
                kleinster = kurs;
            }
        }
        return kleinster;
    }

    public static double veraenderungProzent(double[] kurse) {
        double juengsterKurs = kurse[kurse.length - 1];
        double aeltesterKurs = kurse[0];
        return (juengsterKurs - aeltesterKurs) / aeltesterKurs * 100;
    }

   
}