package jar.model;

import jakarta.persistence.*;

@Entity
public class Joueur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String nom;

    private String motDePasse;

    public Joueur() {}

    public Joueur(String nom, String motDePasse) {
        this.nom = nom;
        this.motDePasse = motDePasse;
    }

    public Long getId()           { return id; }
    public String getNom()        { return nom; }
    public String getMotDePasse() { return motDePasse; }
}
