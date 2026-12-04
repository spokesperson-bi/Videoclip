
/**
 * Beschreiben Sie hier die Klasse Videoclip.
 * 
 * @author (Ihr Name) 
 * @version (eine Versionsnummer oder ein Datum)
 */
public class Videoclip extends Vertex
{
    String titel;
    double laenge;
    Nutzer bereitsteller;
    
    public Videoclip(String pID, String pTitel, Nutzer pBereitsteller, double pLaenge){
        super(pID);
        titel=pTitel;
        laenge=pLaenge;
        bereitsteller=pBereitsteller;
    }
    public String gibTitel(){
        return titel;
    }
    public Nutzer gibBereitsteller(){
        return bereitsteller;
    }
    public double gibLaenge(){
        return laenge;
    }
    
}