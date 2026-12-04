
/**
 * Beschreiben Sie hier die Klasse Nutzer.
 * 
 * @author (Ihr Name) 
 * @version (eine Versionsnummer oder ein Datum)
 */
public class Nutzer
{
    String nutzername;
    String passwort;
    public Nutzer(String pNutzername, String pPasswort)
    {
        nutzername=pNutzername;
        passwort=pPasswort;
    }
    public String gibNutzername(){
        return nutzername;
    }
    public boolean pruefePasswort(String pPasswort){
        if(pPasswort.equals(passwort)){
            return true;
        }
        return false;
    }
}