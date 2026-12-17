/**
 * Beschreiben Sie hier die Klasse Vorschlagsystem.
 * 
 * @author (Ihr Name) 
 * @version (eine Versionsnummer oder ein Datum)
 */
public class Vorschlagsystem
{
    Graph historie = new Graph();
    List<Nutzer> nutzer = new List<Nutzer>();
    /**
     * Konstruktor für Objekte der Klasse Vorschlagsystem
     */
    public Vorschlagsystem()
    {
        
    }
    public void erstelleGraphAusAufgabe(){
        Nutzer dU = new Nutzer("root","");
        
        historie.addVertex(new Videoclip("WUR21","Wurfzelt einklappen - so gehts", dU, 21));
        historie.addVertex(new Videoclip("TAG20","Tag X Zusammenfassung", dU,20));
        historie.addVertex(new Videoclip("BES2","Best of Mottowoche",dU,2));
        historie.addVertex(new Videoclip("REP18","Report Download Desaster",dU,18));
        historie.addVertex(new Videoclip("CHI3","Chillout Remix",dU,3));
        historie.addVertex(new Videoclip("KLA10","Klappstuhl Fails",dU,10));
        historie.addVertex(new Videoclip("DEB4","Debugger benutzen - so gehts",dU,4));
        historie.addVertex(new Videoclip("TOP20","Top Five Java Tips",dU,20));
        historie.addVertex(new Videoclip("MEI13","Meine Top Ten Campingplätze",dU,13));
        historie.addVertex(new Videoclip("ONL16","Online auf dem Campingplatz",dU,16));
        historie.addVertex(new Videoclip("DIE5","Die besten Programiersprachen",dU,5));;
         
        historie.addEdge(new Edge(historie.getVertex("WUR21"),historie.getVertex("TAG20"),7.0));
        historie.addEdge(new Edge(historie.getVertex("WUR21"),historie.getVertex("KLA10"),18));
        historie.addEdge(new Edge(historie.getVertex("Tag20"),historie.getVertex("BES2"),41));
        historie.addEdge(new Edge(historie.getVertex("WUR21"),historie.getVertex("CHI3"),58));
        historie.addEdge(new Edge(historie.getVertex("KLA10"),historie.getVertex("MEI13"),14));
        historie.addEdge(new Edge(historie.getVertex("MEI13"),historie.getVertex("ONL16"),2));
        historie.addEdge(new Edge(historie.getVertex("MEI13"),historie.getVertex("CHI3"),15));
        historie.addEdge(new Edge(historie.getVertex("ONL16"),historie.getVertex("CHI3"),23));
        historie.addEdge(new Edge(historie.getVertex("BES2"),historie.getVertex("REP18"),17));
        historie.addEdge(new Edge(historie.getVertex("CHI3"),historie.getVertex("REP18"),6));
        historie.addEdge(new Edge(historie.getVertex("REP18"),historie.getVertex("DEB4"),12));
        historie.addEdge(new Edge(historie.getVertex("CHI3"),historie.getVertex("TOP20"),27));
        historie.addEdge(new Edge(historie.getVertex("TOP20"),historie.getVertex("DEB4"),31));
        historie.addEdge(new Edge(historie.getVertex("TOP20"),historie.getVertex("DIE5"),8));
        historie.addEdge(new Edge(historie.getVertex("DEB4"),historie.getVertex("DIE5"),19));
        
    }
    public void ergaenzeOnlineSitzung(List<Videoclip> pListe){
        pListe.toFirst();
        List<Videoclip> l1 = pListe;
        while(pListe.hasAccess()){
            l1.toFirst();
            while(l1.hasAccess()){
                if(l1.getContent().getID()==pListe.getContent().getID()){
                    historie.addEdge(new Edge(historie.getVertex(l1.getContent().getID()),historie.getVertex(pListe.getContent().getID()),historie.getEdge(l1.getContent(),pListe.getContent()).getWeight()+1));
                }else{
                    historie.addEdge(new Edge(historie.getVertex(l1.getContent().getID()),historie.getVertex(pListe.getContent().getID()),1));
                }
                l1.next();
            }
            pListe.next();
        }
    }
    public List<Videoclip> ermittle(Videoclip pVideoclip, int pWert){
        List<Videoclip> ret = new List<Videoclip>();
        historie.setAllVertexMarks(false);
        Queue<Vertex> q = new Queue<Vertex>();
        pVideoclip.setMark(true);
        q.enqueue(pVideoclip);
        while(!q.isEmpty()){
            Vertex akt = q.front();
            q.dequeue();
            List<Vertex> n = historie.getNeighbours(akt);
            n.toFirst();
            while(n.hasAccess()){
                Vertex v = n.getContent();
                Edge e = historie.getEdge(akt, v);
                if(!v.isMarked()&&e.getWeight()>=pWert){
                    v.setMark(true);
                    q.enqueue(v);
                    ret.append((Videoclip) v);
                }
                n.next();
            }
        }
        return ret;
    }

    
}