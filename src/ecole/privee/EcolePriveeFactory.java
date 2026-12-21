package ecole.privee;

import java.util.Date;

/**
 * Fabrique de la ligne de produit "privee".
 * Generee automatiquement a partir du modele UML.
 */
public final class EcolePriveeFactory {

    private EcolePriveeFactory() {
    }

    public static Etudiant creerEtudiant() {
        return new Etudiant();
    }

    public static Etudiant creerEtudiant(int id, String nom, String prenom) {
        return new Etudiant(id, nom, prenom);
    }

    public static Note creerNote() {
        return new Note();
    }

    public static Note creerNote(int id, float valeur) {
        return new Note(id, valeur);
    }

    public static Professeur creerProfesseur() {
        return new Professeur();
    }

    public static Professeur creerProfesseur(int id, String nom, String matiere) {
        return new Professeur(id, nom, matiere);
    }

    public static Paiment creerPaiment() {
        return new Paiment();
    }

    public static Paiment creerPaiment(int id, float montant, Date date) {
        return new Paiment(id, montant, date);
    }
}
