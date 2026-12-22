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
    private List<Note> notes = new ArrayList<>();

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

    public List<Note> getNotes() {
        return Collections.unmodifiableList(notes);
    }

    public void addNote(Note x) {
        if (x != null && !notes.contains(x)) {
            notes.add(x);
            x.setProfesseur(this);
        }
    }

    public void removeNote(Note x) {
        if (x != null && notes.remove(x)) {
            x.setProfesseur(null);
        }
    }

    public void noter() {
        throw new UnsupportedOperationException("Operation UML non implementee : Professeur.noter");
    }

    /** Contrainte OCL NomObligatoire : self.nom <> '' */
    public boolean verifierNomObligatoire() {
        return (this.getNom() != null && !this.getNom().isEmpty());
    }

    /** Contrainte OCL MatiereObligatoire : self.matiere <> '' */
    public boolean verifierMatiereObligatoire() {
        return (this.getMatiere() != null && !this.getMatiere().isEmpty());
    }

    /** Contrainte OCL MatiereValide : Set{'Math','Informatique','Physique','Chimie'}->includes(self.matiere) */
    public boolean verifierMatiereValide() {
        return java.util.Arrays.asList("Math","Informatique","Physique","Chimie").contains(this.getMatiere());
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
