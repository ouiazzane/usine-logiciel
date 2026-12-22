package ecole.publique;

import java.util.Date;

/**
 * Fabrique de la ligne de produit "publique".
 * Generee automatiquement a partir du modele UML.
 */
public final class EcolePubliqueFactory {

    private EcolePubliqueFactory() {
    }

    public static Etudiant creerEtudiant() {
        return new Etudiant();
    }

    public static Etudiant creerEtudiant(int id, String nom, String prenom, String email) {
        return new Etudiant(id, nom, prenom, email);
    }

    public static Professeur creerProfesseur() {
        return new Professeur();
    }

    public static Professeur creerProfesseur(int id, String nom, String matiere) {
        return new Professeur(id, nom, matiere);
    }

    public static Note creerNote() {
        return new Note();
    }

    public static Note creerNote(int id, float valeur) {
        return new Note(id, valeur);
    }

    public static Email creerEmail() {
        return new Email();
    }

    public static Email creerEmail(String objet) {
        return new Email(objet);
    }
}
