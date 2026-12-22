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

    public static Etudiant creerEtudiant(int id, String nom, String prenom, String email, String telephone) {
        return new Etudiant(id, nom, prenom, email, telephone);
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

    public static Paiement creerPaiement() {
        return new Paiement();
    }

    public static Paiement creerPaiement(int id, String numero, float montant, Date date) {
        return new Paiement(id, numero, montant, date);
    }

    public static CarteBancaire creerCarteBancaire() {
        return new CarteBancaire();
    }

    public static CarteBancaire creerCarteBancaire(String numeroCarte, String titulaire, Date dateExpiration) {
        return new CarteBancaire(numeroCarte, titulaire, dateExpiration);
    }

    public static Email creerEmail() {
        return new Email();
    }

    public static Email creerEmail(String objet) {
        return new Email(objet);
    }

    public static SMS creerSMS() {
        return new SMS();
    }
}
