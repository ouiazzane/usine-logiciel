package ecole.privee;

import java.util.*;

/**
 * Classe generee automatiquement a partir du modele UML (ligne de produit : privee).
 * Ne pas modifier : regenerer avec generate.xsl.
 */
public class CarteBancaire extends ModePaiement {

    private String numeroCarte;
    private String titulaire;
    private Date dateExpiration;

    public CarteBancaire() {
    }

    public CarteBancaire(String numeroCarte, String titulaire, Date dateExpiration) {
        this.numeroCarte = numeroCarte;
        this.titulaire = titulaire;
        this.dateExpiration = dateExpiration;
    }

    public String getNumeroCarte() {
        return numeroCarte;
    }

    public void setNumeroCarte(String numeroCarte) {
        this.numeroCarte = numeroCarte;
    }

    public String getTitulaire() {
        return titulaire;
    }

    public void setTitulaire(String titulaire) {
        this.titulaire = titulaire;
    }

    public Date getDateExpiration() {
        return dateExpiration;
    }

    public void setDateExpiration(Date dateExpiration) {
        this.dateExpiration = dateExpiration;
    }

    /** Contrainte OCL NumeroCarteValide : self.numeroCarte.size() = 16 */
    public boolean verifierNumeroCarteValide() {
        return this.getNumeroCarte().length() == 16;
    }

    /** Contrainte OCL EmailClientCarte : self.paiement.etudiant.email <> '' */
    public boolean verifierEmailClientCarte() {
        try {
            return (this.getPaiement().getEtudiant().getEmail() != null && !this.getPaiement().getEtudiant().getEmail().isEmpty());
        } catch (NullPointerException e) {
            return false;
        }
    }

    /** Retourne la liste des contraintes violees (vide si l'objet est valide). */
    public List<String> validate() {
        List<String> errors = new ArrayList<>();
        errors.addAll(super.validate());
        if (!verifierNumeroCarteValide()) {
            errors.add("NumeroCarteValide");
        }
        if (!verifierEmailClientCarte()) {
            errors.add("EmailClientCarte");
        }
        return errors;
    }

    /** Leve une IllegalStateException si au moins une contrainte est violee. */
    public void valider() {
        List<String> errors = validate();
        if (!errors.isEmpty()) {
            throw new IllegalStateException("CarteBancaire invalide : " + errors);
        }
    }

    @Override
    public String toString() {
        return "CarteBancaire{numeroCarte=" + numeroCarte + ", titulaire=" + titulaire + ", dateExpiration=" + dateExpiration + "}";
    }
}
