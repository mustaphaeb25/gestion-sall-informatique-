public class Post {
    private int id;
    private String etat;
    private Integer etudiantId; // peut être null si aucun étudiant

    public Post(int id, String etat) {
        this(id, etat, null);
    }

    public Post(int id, String etat, Integer etudiantId) {
        this.id = id;
        this.etat = etat;
        this.etudiantId = etudiantId;
    }

    public int getId() {
        return id;
    }

    public String getEtat() {
        return etat;
    }

    public void setEtat(String etat) {
        this.etat = etat;
    }

    public Integer getEtudiantId() {
        return etudiantId;
    }

    public void setEtudiantId(Integer etudiantId) {
        this.etudiantId = etudiantId;
    }
}
