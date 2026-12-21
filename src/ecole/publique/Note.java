package ecole.publique;

import java.util.*;

/**
 * Classe generee automatiquement a partir du modele UML (ligne de produit : publique).
 * Ne pas modifier : regenerer avec generate.xsl.
 */
public class Note {

    private int id;
    private float valeur;
    private Etudiant etudiant;
    private List<Professeur> professeurs = new ArrayList<>();

    public Note() {
    }

    public Note(int id, float valeur) {
        this.id = id;
        this.valeur = valeur;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public float getValeur() {
        return valeur;
    }

    public void setValeur(float valeur) {
        this.valeur = valeur;
    }

    public Etudiant getEtudiant() {
        return etudiant;
    }

    public void setEtudiant(Etudiant x) {
        Etudiant old = this.etudiant;
        if (old == x) {
            return;
        }
        this.etudiant = x;
        if (old != null) {
            old.removeNote(this);
        }
        if (x != null) {
            x.addNote(this);
        }
    }

    public List<Professeur> getProfesseurs() {
        return Collections.unmodifiableList(professeurs);
    }

    public void addProfesseur(Professeur x) {
        if (x != null && !professeurs.contains(x)) {
            professeurs.add(x);
            x.setNote(this);
        }
    }

    public void removeProfesseur(Professeur x) {
        if (x != null && professeurs.remove(x)) {
            x.setNote(null);
        }
    }

    public void calculer() {
        throw new UnsupportedOperationException("Operation UML non implementee : Note.calculer");
    }

    /** Contrainte OCL NotePositive : self.valeur >= 0 */
    public boolean verifierNotePositive() {
        return this.valeur >= 0;
    }

    /** Contrainte OCL NoteMaximale : self.valeur <= 20 */
    public boolean verifierNoteMaximale() {
        return this.valeur <= 20;
    }

    /** Contrainte OCL NoteValide : self.valeur >= 0 and self.valeur <= 20 */
    public boolean verifierNoteValide() {
        return this.valeur >= 0 && this.valeur <= 20;
    }

    /** Retourne la liste des contraintes violees (vide si l'objet est valide). */
    public List<String> validate() {
        List<String> errors = new ArrayList<>();
        if (!verifierNotePositive()) {
            errors.add("NotePositive");
        }
        if (!verifierNoteMaximale()) {
            errors.add("NoteMaximale");
        }
        if (!verifierNoteValide()) {
            errors.add("NoteValide");
        }
        return errors;
    }

    /** Leve une IllegalStateException si au moins une contrainte est violee. */
    public void valider() {
        List<String> errors = validate();
        if (!errors.isEmpty()) {
            throw new IllegalStateException("Note invalide : " + errors);
        }
    }

    @Override
    public String toString() {
        return "Note{id=" + id + ", valeur=" + valeur + "}";
    }
}
