package ecole.formation;

import java.util.*;

/**
 * Classe generee automatiquement a partir du modele UML (ligne de produit : formation).
 * Ne pas modifier : regenerer avec generate.xsl.
 */
public abstract class ModePaiement {

    private int id;
    private Paiement paiement;

    public ModePaiement() {
    }

    public ModePaiement(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Paiement getPaiement() {
        return paiement;
    }

    public void setPaiement(Paiement x) {
        Paiement old = this.paiement;
        if (old == x) {
            return;
        }
        this.paiement = x;
        if (old != null) {
            old.setModePaiement(null);
        }
        if (x != null) {
            x.setModePaiement(this);
        }
    }

    /** Retourne la liste des contraintes violees (vide si l'objet est valide). */
    public List<String> validate() {
        List<String> errors = new ArrayList<>();
        return errors;
    }

    /** Leve une IllegalStateException si au moins une contrainte est violee. */
    public void valider() {
        List<String> errors = validate();
        if (!errors.isEmpty()) {
            throw new IllegalStateException("ModePaiement invalide : " + errors);
        }
    }

    @Override
    public String toString() {
        return "ModePaiement{id=" + id + "}";
    }
}
