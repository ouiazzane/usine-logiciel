package ecole.formation;

import java.util.*;

/**
 * Classe generee automatiquement a partir du modele UML (ligne de produit : formation).
 * Ne pas modifier : regenerer avec generate.xsl.
 */
public class Paiment {

    private int id;
    private float montant;
    private Date date;
    private Etudiant etudiant;

    public Paiment() {
    }

    public Paiment(int id, float montant, Date date) {
        this.id = id;
        this.montant = montant;
        this.date = date;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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
            old.removePaiment(this);
        }
        if (x != null) {
            x.addPaiment(this);
        }
    }

    public void payer() {
        throw new UnsupportedOperationException("Operation UML non implementee : Paiment.payer");
    }

    /** Contrainte OCL MontantPositif : self.montant > 0 */
    public boolean verifierMontantPositif() {
        return this.montant > 0;
    }

    /** Contrainte OCL DateObligatoire : not self.date.oclIsUndefined() */
    public boolean verifierDateObligatoire() {
        return this.date != null;
    }

    /** Contrainte OCL NumeroObligatoire : self.numero <> '' */
    public boolean verifierNumeroObligatoire() {
        throw new UnsupportedOperationException("Contrainte OCL NumeroObligatoire non supportee : attribut(s) numero absent(s) de Paiment");
    }

    /** Contrainte OCL MontantMinimum : self.montant >= 100 */
    public boolean verifierMontantMinimum() {
        return this.montant >= 100;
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
        if (!verifierMontantMinimum()) {
            errors.add("MontantMinimum");
        }
        return errors;
    }

    /** Leve une IllegalStateException si au moins une contrainte est violee. */
    public void valider() {
        List<String> errors = validate();
        if (!errors.isEmpty()) {
            throw new IllegalStateException("Paiment invalide : " + errors);
        }
    }

    @Override
    public String toString() {
        return "Paiment{id=" + id + ", montant=" + montant + ", date=" + date + "}";
    }
}
