package ecole.privee;

import java.util.*;

/**
 * Classe generee automatiquement a partir du modele UML (ligne de produit : privee).
 * Ne pas modifier : regenerer avec generate.xsl.
 */
public class Etudiant {

    private int id;
    private String nom;
    private String prenom;
    private List<Note> notes = new ArrayList<>();
    private List<Paiment> paiments = new ArrayList<>();

    public Etudiant() {
    }

    public Etudiant(int id, String nom, String prenom) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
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

    public List<Paiment> getPaiments() {
        return Collections.unmodifiableList(paiments);
    }

    public void addPaiment(Paiment x) {
        if (x != null && !paiments.contains(x)) {
            paiments.add(x);
            x.setEtudiant(this);
        }
    }

    public void removePaiment(Paiment x) {
        if (x != null && paiments.remove(x)) {
            x.setEtudiant(null);
        }
    }

    public void sInscrire() {
        throw new UnsupportedOperationException("Operation UML non implementee : Etudiant.sInscrire");
    }

    /** Contrainte OCL NomObligatoire : self.nom <> '' */
    public boolean verifierNomObligatoire() {
        return (this.nom != null && !this.nom.isEmpty());
    }

    /** Contrainte OCL PrenomObligatoire : self.prenom <> '' */
    public boolean verifierPrenomObligatoire() {
        return (this.prenom != null && !this.prenom.isEmpty());
    }

    /** Contrainte OCL NomPrenomDifferents : self.nom <> self.prenom */
    public boolean verifierNomPrenomDifferents() {
        return !java.util.Objects.equals(this.nom, this.prenom);
    }

    /** Contrainte OCL EtudiantIdentifiable : not self.nom.oclIsUndefined() and not self.prenom.oclIsUndefined() */
    public boolean verifierEtudiantIdentifiable() {
        return this.nom != null && this.prenom != null;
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
        return "Etudiant{id=" + id + ", nom=" + nom + ", prenom=" + prenom + "}";
    }
}
