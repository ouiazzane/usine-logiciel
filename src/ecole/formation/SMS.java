package ecole.formation;

import java.util.*;

/**
 * Classe generee automatiquement a partir du modele UML (ligne de produit : formation).
 * Ne pas modifier : regenerer avec generate.xsl.
 */
public class SMS extends Notification {


    public SMS() {
    }

    /** Retourne la liste des contraintes violees (vide si l'objet est valide). */
    public List<String> validate() {
        List<String> errors = new ArrayList<>();
        errors.addAll(super.validate());
        return errors;
    }

    /** Leve une IllegalStateException si au moins une contrainte est violee. */
    public void valider() {
        List<String> errors = validate();
        if (!errors.isEmpty()) {
            throw new IllegalStateException("SMS invalide : " + errors);
        }
    }

    @Override
    public String toString() {
        return "SMS{}";
    }
}
