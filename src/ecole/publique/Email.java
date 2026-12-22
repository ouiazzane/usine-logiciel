package ecole.publique;

import java.util.*;

/**
 * Classe generee automatiquement a partir du modele UML (ligne de produit : publique).
 * Ne pas modifier : regenerer avec generate.xsl.
 */
public class Email extends Notification {

    private String objet;

    public Email() {
    }

    public Email(String objet) {
        this.objet = objet;
    }

    public String getObjet() {
        return objet;
    }

    public void setObjet(String objet) {
        this.objet = objet;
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
            throw new IllegalStateException("Email invalide : " + errors);
        }
    }

    @Override
    public String toString() {
        return "Email{objet=" + objet + "}";
    }
}
