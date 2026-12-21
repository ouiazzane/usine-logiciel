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

    public static Etudiant creerEtudiant(int id, String nom, String prenom) {
        return new Etudiant(id, nom, prenom);
    }

    public static Paiment creerPaiment() {
        return new Paiment();
    }

    public static Paiment creerPaiment(int id, float montant, Date date) {
        return new Paiment(id, montant, date);
    }
}
