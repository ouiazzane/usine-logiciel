package ecole.formation;

import java.util.Date;

/**
 * Fabrique de la ligne de produit "formation".
 * Generee automatiquement a partir du modele UML.
 */
public final class EcoleFormationFactory {

    private EcoleFormationFactory() {
    }

    public static Etudiant creerEtudiant() {
        return new Etudiant();
    }

    public static Etudiant creerEtudiant(int id, String nom, String prenom, String telephone) {
        return new Etudiant(id, nom, prenom, telephone);
    }

    public static Paiement creerPaiement() {
        return new Paiement();
    }

    public static Paiement creerPaiement(int id, String numero, float montant, Date date) {
        return new Paiement(id, numero, montant, date);
    }

    public static Especes creerEspeces() {
        return new Especes();
    }

    public static Especes creerEspeces(float montantRecu) {
        return new Especes(montantRecu);
    }

    public static SMS creerSMS() {
        return new SMS();
    }
}
