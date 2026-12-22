package ecole.publique;

import java.util.*;

/**
 * Classe generee automatiquement a partir du modele UML (ligne de produit : publique).
 * Ne pas modifier : regenerer avec generate.xsl.
 */
public class Etudiant {

    private int id;
    private String nom;
    private String prenom;
    private String email;
    private List<Note> notes = new ArrayList<>();
    private List<Notification> notifications = new ArrayList<>();

    public Etudiant() {
    }

    public Etudiant(int id, String nom, String prenom, String email) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<Note> getNotes() {
        return Collections.unmodifiableList(notes);
    }

    public void addNote(Note x) {
        if (x != null && !notes.contains(x)) {
            notes.add(x);
            x.setEtudiant(this);
        }
    }

    public void removeNote(Note x) {
        if (x != null && notes.remove(x)) {
            x.setEtudiant(null);
        }
    }

    public List<Notification> getNotifications() {
        return Collections.unmodifiableList(notifications);
    }

    public void addNotification(Notification x) {
        if (x != null && !notifications.contains(x)) {
            notifications.add(x);
            x.setEtudiant(this);
        }
    }

    public void removeNotification(Notification x) {
        if (x != null && notifications.remove(x)) {
            x.setEtudiant(null);
        }
    }

    public void sInscrire() {
        throw new UnsupportedOperationException("Operation UML non implementee : Etudiant.sInscrire");
    }

    /** Contrainte OCL NomObligatoire : self.nom <> '' */
    public boolean verifierNomObligatoire() {
        return (this.getNom() != null && !this.getNom().isEmpty());
    }

    /** Contrainte OCL PrenomObligatoire : self.prenom <> '' */
    public boolean verifierPrenomObligatoire() {
        return (this.getPrenom() != null && !this.getPrenom().isEmpty());
    }

    /** Contrainte OCL NomPrenomDifferents : self.nom <> self.prenom */
    public boolean verifierNomPrenomDifferents() {
        return !java.util.Objects.equals(this.getNom(), this.getPrenom());
    }

    /** Contrainte OCL EtudiantIdentifiable : not self.nom.oclIsUndefined() and not self.prenom.oclIsUndefined() */
    public boolean verifierEtudiantIdentifiable() {
        return this.getNom() != null && this.getPrenom() != null;
    }

    /** Contrainte OCL EmailObligatoire : self.email <> '' */
    public boolean verifierEmailObligatoire() {
        return (this.getEmail() != null && !this.getEmail().isEmpty());
    }

    /** Retourne la liste des contraintes violees (vide si l'objet est valide). */
    public List<String> validate() {
        List<String> errors = new ArrayList<>();
        if (!verifierNomObligatoire()) {
            errors.add("NomObligatoire");
        }
        if (!verifierPrenomObligatoire()) {
            errors.add("PrenomObligatoire");
        }
        if (!verifierNomPrenomDifferents()) {
            errors.add("NomPrenomDifferents");
        }
        if (!verifierEtudiantIdentifiable()) {
            errors.add("EtudiantIdentifiable");
        }
        if (!verifierEmailObligatoire()) {
            errors.add("EmailObligatoire");
        }
        return errors;
    }

    /** Leve une IllegalStateException si au moins une contrainte est violee. */
    public void valider() {
        List<String> errors = validate();
        if (!errors.isEmpty()) {
            throw new IllegalStateException("Etudiant invalide : " + errors);
        }
    }

    @Override
    public String toString() {
        return "Etudiant{id=" + id + ", nom=" + nom + ", prenom=" + prenom + ", email=" + email + "}";
    }
}
