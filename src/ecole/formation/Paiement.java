package ecole.formation;

import java.util.*;

/**
 * Classe generee automatiquement a partir du modele UML (ligne de produit : formation).
 * Ne pas modifier : regenerer avec generate.xsl.
 */
public class Paiement {

    private int id;
    private String numero;
    private float montant;
    private Date date;
    private Etudiant etudiant;
    private ModePaiement modePaiement;

    public Paiement() {
    }

    public Paiement(int id, String numero, float montant, Date date) {
        this.id = id;
        this.numero = numero;
        this.montant = montant;
        this.date = date;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public float getMontant() {
        return montant;
    }

    public void setMontant(float montant) {
        this.montant = montant;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public Etudiant getEtudiant() {
        return etudiant;
    }

    public void setEtudiant(Etudiant x) {
        Etudiant old = this.etudiant;
        if (old == x) {
            return;
        }
        this.etudiant = x;
        if (old != null) {
            old.removePaiement(this);
        }
        if (x != null) {
            x.addPaiement(this);
        }
    }

    public ModePaiement getModePaiement() {
        return modePaiement;
    }

    public void setModePaiement(ModePaiement x) {
        ModePaiement old = this.modePaiement;
        if (old == x) {
            return;
        }
        this.modePaiement = x;
        if (old != null) {
            old.setPaiement(null);
        }
        if (x != null) {
            x.setPaiement(this);
        }
    }

    public void payer() {
        throw new UnsupportedOperationException("Operation UML non implementee : Paiement.payer");
    }

    /** Contrainte OCL MontantPositif : self.montant > 0 */
    public boolean verifierMontantPositif() {
        return this.getMontant() > 0;
    }

    /** Contrainte OCL DateObligatoire : not self.date.oclIsUndefined() */
    public boolean verifierDateObligatoire() {
        return this.getDate() != null;
    }

    /** Contrainte OCL NumeroObligatoire : self.numero <> '' */
    public boolean verifierNumeroObligatoire() {
        return (this.getNumero() != null && !this.getNumero().isEmpty());
    }

    /** Contrainte OCL MontantMinimum : self.montant >= 100 */
    public boolean verifierMontantMinimum() {
        return this.getMontant() >= 100;
    }

    /** Retourne la liste des contraintes violees (vide si l'objet est valide). */
    public List<String> validate() {
        List<String> errors = new ArrayList<>();
        if (!verifierMontantPositif()) {
            errors.add("MontantPositif");
        }
        if (!verifierDateObligatoire()) {
            errors.add("DateObligatoire");
        }
        if (!verifierNumeroObligatoire()) {
            errors.add("NumeroObligatoire");
        }
        if (!verifierMontantMinimum()) {
            errors.add("MontantMinimum");
        }
        return errors;
    }

    /** Leve une IllegalStateException si au moins une contrainte est violee. */
    public void valider() {
        List<String> errors = validate();
        if (!errors.isEmpty()) {
            throw new IllegalStateException("Paiement invalide : " + errors);
        }
    }

    @Override
    public String toString() {
        return "Paiement{id=" + id + ", numero=" + numero + ", montant=" + montant + ", date=" + date + "}";
    }
}
