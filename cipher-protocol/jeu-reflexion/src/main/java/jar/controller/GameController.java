package jar.controller;

import jar.model.Joueur;
import jar.model.Partie;
import jar.repository.JoueurRepository;
import jar.repository.PartieRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Controller
public class GameController {

    @Autowired
    private PartieRepository partieRepository;

    @Autowired
    private JoueurRepository joueurRepository;

    private static final List<String> IMAGES = Arrays.asList(
        "planete1.png", "planete2.png", "planete3.png",
        "planete4.png", "planete5.png", "planete6.png",
        "planete7.png", "planete8.png", "planete9.png"
    );

    // ── Helpers ─────────────────────────────────────────────────────

    private String nomDepuisSession(HttpSession session) {
        return (String) session.getAttribute("nomJoueur");
    }

    private boolean estConnecte(HttpSession session) {
        return nomDepuisSession(session) != null;
    }

    // ── Page d'accueil ──────────────────────────────────────────────
    @GetMapping("/")
    public String index() {
        return "index";
    }

    // ── Inscription ─────────────────────────────────────────────────
    @PostMapping("/inscrire")
    public String inscrire(@RequestParam String nom,
                           @RequestParam String motDePasse,
                           Model model) {
        if (nom == null || nom.trim().isEmpty()) {
            model.addAttribute("erreurInscription", "Le nom ne peut pas être vide.");
            return "index";
        }
        if (motDePasse == null || motDePasse.trim().isEmpty()) {
            model.addAttribute("erreurInscription", "Le mot de passe ne peut pas être vide.");
            return "index";
        }
        if (joueurRepository.findByNom(nom.trim()).isPresent()) {
            model.addAttribute("erreurInscription", "Ce nom est déjà pris. Choisissez un autre nom.");
            return "index";
        }
        joueurRepository.save(new Joueur(nom.trim(), motDePasse));
        model.addAttribute("succes", "Compte créé ! Vous pouvez maintenant vous connecter.");
        return "index";
    }

    // ── Connexion ───────────────────────────────────────────────────
    @PostMapping("/connexion")
    public String connexion(@RequestParam String nom,
                            @RequestParam String motDePasse,
                            HttpSession session,
                            Model model) {
        if (nom == null || nom.trim().isEmpty() || motDePasse == null) {
            model.addAttribute("erreurConnexion", "Veuillez remplir tous les champs.");
            return "index";
        }

        Optional<Joueur> joueurOpt = joueurRepository.findByNom(nom.trim());

        if (joueurOpt.isEmpty() || !joueurOpt.get().getMotDePasse().equals(motDePasse)) {
            model.addAttribute("erreurConnexion", "Nom ou mot de passe incorrect.");
            return "index";
        }

        // Store player name in session — persists across all redirects
        session.setAttribute("nomJoueur", nom.trim());

        return "redirect:/menu";
    }

    // ── Menu ────────────────────────────────────────────────────────
    @GetMapping("/menu")
    public String menu(HttpSession session, Model model) {
        if (!estConnecte(session)) return "redirect:/";

        String nom = nomDepuisSession(session);
        List<Partie> partiesSauvegardees = partieRepository.findByNomJoueurAndTermineeFalse(nom);
        model.addAttribute("nomJoueur", nom);
        model.addAttribute("partiesSauvegardees", partiesSauvegardees);
        return "menu";
    }

    // ── Nouvelle partie ─────────────────────────────────────────────
    @PostMapping("/commencer")
    public String commencer(HttpSession session, Model model) {
        if (!estConnecte(session)) return "redirect:/";

        String nom = nomDepuisSession(session);
        model.addAttribute("nomJoueur", nom);
        model.addAttribute("scoreInitial", 0);
        model.addAttribute("niveauInitial", 1);
        model.addAttribute("sequenceInitiale", "");
        model.addAttribute("partieId", -1);
        model.addAttribute("grilleImages", IMAGES);
        return "jeu";
    }

    // ── Reprendre une partie ────────────────────────────────────────
    @GetMapping("/reprendre/{id}")
    public String reprendre(@PathVariable Long id, HttpSession session, Model model) {
        if (!estConnecte(session)) return "redirect:/";

        Optional<Partie> partieOpt = partieRepository.findById(id);
        if (partieOpt.isEmpty()) return "redirect:/menu";

        Partie partie = partieOpt.get();

        // Security: game must belong to the logged-in player
        if (!partie.getNomJoueur().equals(nomDepuisSession(session))) {
            return "redirect:/menu";
        }

        model.addAttribute("nomJoueur", partie.getNomJoueur());
        model.addAttribute("scoreInitial", partie.getScore());
        model.addAttribute("niveauInitial", partie.getNiveau());
        model.addAttribute("sequenceInitiale",
            partie.getSequenceSauvegardee() != null ? partie.getSequenceSauvegardee() : "");
        model.addAttribute("partieId", partie.getId());
        model.addAttribute("grilleImages", IMAGES);
        return "jeu";
    }

    // ── Sauvegarder ─────────────────────────────────────────────────
    @PostMapping("/sauvegarder")
    public String sauvegarder(@RequestParam int score,
                              @RequestParam int niveau,
                              @RequestParam(defaultValue = "") String sequence,
                              @RequestParam(defaultValue = "-1") Long partieId,
                              HttpSession session) {

        if (!estConnecte(session)) return "redirect:/";
        String nom = nomDepuisSession(session);

        if (partieId != null && partieId > 0) {
            Optional<Partie> existante = partieRepository.findById(partieId);
            if (existante.isPresent() && existante.get().getNomJoueur().equals(nom)) {
                Partie p = existante.get();
                p.setScore(score);
                p.setNiveau(niveau);
                p.setSequenceSauvegardee(sequence);
                p.setTerminee(false);
                partieRepository.save(p);
                return "redirect:/menu";
            }
        }

        partieRepository.save(new Partie(nom, score, niveau, sequence, false));
        return "redirect:/menu";
    }

    // ── Terminer ────────────────────────────────────────────────────
    @PostMapping("/terminer")
    public String terminer(@RequestParam int score,
                           @RequestParam int niveau,
                           @RequestParam(defaultValue = "-1") Long partieId,
                           HttpSession session) {

        if (!estConnecte(session)) return "redirect:/";
        String nom = nomDepuisSession(session);

        if (partieId != null && partieId > 0) {
            Optional<Partie> existante = partieRepository.findById(partieId);
            if (existante.isPresent() && existante.get().getNomJoueur().equals(nom)) {
                Partie p = existante.get();
                p.setScore(score);
                p.setNiveau(niveau);
                p.setSequenceSauvegardee(null);
                p.setTerminee(true);
                partieRepository.save(p);
                return "redirect:/dashboard";
            }
        }

        partieRepository.save(new Partie(nom, score, niveau, null, true));
        return "redirect:/dashboard";
    }

    // ── Dashboard ───────────────────────────────────────────────────
    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        if (!estConnecte(session)) return "redirect:/";

        String nom = nomDepuisSession(session);
        model.addAttribute("nomJoueur", nom);
        List<Partie> historique = partieRepository.findByTermineeTrue();
        historique.sort((a, b) -> b.getScore() - a.getScore());
        model.addAttribute("historique", historique);
        return "dashboard";
    }

    // ── Déconnexion ─────────────────────────────────────────────────
    @GetMapping("/deconnecter")
    public String deconnecter(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
