package jar.model;

import jakarta.persistence.*;

@Entity
public class Partie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nomJoueur;
    private int score;
    private int niveau;

    @Column(length = 500)
    private String sequenceSauvegardee;

    private boolean terminee;

    public Partie() {}

    public Partie(String nomJoueur, int score, int niveau,
                  String sequenceSauvegardee, boolean terminee) {
        this.nomJoueur = nomJoueur;
        this.score = score;
        this.niveau = niveau;
        this.sequenceSauvegardee = sequenceSauvegardee;
        this.terminee = terminee;
    }

    // Getters
    public Long getId()                    { return id; }
    public String getNomJoueur()           { return nomJoueur; }
    public int getScore()                  { return score; }
    public int getNiveau()                 { return niveau; }
    public String getSequenceSauvegardee() { return sequenceSauvegardee; }
    public boolean isTerminee()            { return terminee; }

    // Setters
    public void setScore(int score)                       { this.score = score; }
    public void setNiveau(int niveau)                     { this.niveau = niveau; }
    public void setSequenceSauvegardee(String seq)        { this.sequenceSauvegardee = seq; }
    public void setTerminee(boolean terminee)             { this.terminee = terminee; }
}
