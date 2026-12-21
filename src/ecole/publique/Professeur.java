package ecole.publique;

import java.util.*;

/**
 * Classe generee automatiquement a partir du modele UML (ligne de produit : publique).
 * Ne pas modifier : regenerer avec generate.xsl.
 */
public class Professeur {

    private int id;
    private String nom;
    private String matiere;
    private Note note;

    public Professeur() {
    }

    public Professeur(int id, String nom, String matiere) {
        this.id = id;
        this.nom = nom;
        this.matiere = matiere;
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

    public String getMatiere() {
        return matiere;
    }

    public void setMatiere(String matiere) {
        this.matiere = matiere;
    }

    public Note getNote() {
        return note;
    }

    public void setNote(Note x) {
        Note old = this.note;
        if (old == x) {
            return;
        }
        this.note = x;
        if (old != null) {
            old.removeProfesseur(this);
        }
        if (x != null) {
            x.addProfesseur(this);
        }
    }

    public void noter() {
        throw new UnsupportedOperationException("Operation UML non implementee : Professeur.noter");
    }

    /** Contrainte OCL NomObligatoire : self.nom <> '' */
    public boolean verifierNomObligatoire() {
        return (this.nom != null && !this.nom.isEmpty());
    }

    /** Contrainte OCL MatiereObligatoire : self.matiere <> '' */
    public boolean verifierMatiereObligatoire() {
        return (this.matiere != null && !this.matiere.isEmpty());
    }

    /** Contrainte OCL MatiereValide : Set{'Math', 'Informatique', 'Physique', 'Chimie'} ->includes(self.matiere) */
    public boolean verifierMatiereValide() {
        return java.util.Arrays.asList("Math", "Informatique", "Physique", "Chimie").contains(this.matiere);
    }

    /** Retourne la liste des contraintes violees (vide si l'objet est valide). */
    public List<String> validate() {
        List<String> errors = new ArrayList<>();
        if (!verifierNomObligatoire()) {
            errors.add("NomObligatoire");
        }
        if (!verifierMatiereObligatoire()) {
            errors.add("MatiereObligatoire");
        }
        if (!verifierMatiereValide()) {
            errors.add("MatiereValide");
        }
        return errors;
    }

    /** Leve une IllegalStateException si au moins une contrainte est violee. */
    public void valider() {
        List<String> errors = validate();
        if (!errors.isEmpty()) {
            throw new IllegalStateException("Professeur invalide : " + errors);
        }
    }

    @Override
    public String toString() {
        return "Professeur{id=" + id + ", nom=" + nom + ", matiere=" + matiere + "}";
    }
}
