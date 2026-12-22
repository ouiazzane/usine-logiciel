package ecole.formation;

import java.util.*;

/**
 * Classe generee automatiquement a partir du modele UML (ligne de produit : formation).
 * Ne pas modifier : regenerer avec generate.xsl.
 */
public class Especes extends ModePaiement {

    private float montantRecu;

    public Especes() {
    }

    public Especes(float montantRecu) {
        this.montantRecu = montantRecu;
    }

    public float getMontantRecu() {
        return montantRecu;
    }

    public void setMontantRecu(float montantRecu) {
        this.montantRecu = montantRecu;
    }

    /** Contrainte OCL MontantSuffisant : self.montantRecu >= self.paiement.montant */
    public boolean verifierMontantSuffisant() {
        try {
            return this.getMontantRecu() >= this.getPaiement().getMontant();
        } catch (NullPointerException e) {
            return false;
        }
    }

    /** Retourne la liste des contraintes violees (vide si l'objet est valide). */
    public List<String> validate() {
        List<String> errors = new ArrayList<>();
        errors.addAll(super.validate());
        if (!verifierMontantSuffisant()) {
            errors.add("MontantSuffisant");
        }
        return errors;
    }

    /** Leve une IllegalStateException si au moins une contrainte est violee. */
    public void valider() {
        List<String> errors = validate();
        if (!errors.isEmpty()) {
            throw new IllegalStateException("Especes invalide : " + errors);
        }
    }

    @Override
    public String toString() {
        return "Especes{montantRecu=" + montantRecu + "}";
    }
}
