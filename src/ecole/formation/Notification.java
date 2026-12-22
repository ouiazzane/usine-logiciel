package ecole.formation;

import java.util.*;

/**
 * Classe generee automatiquement a partir du modele UML (ligne de produit : formation).
 * Ne pas modifier : regenerer avec generate.xsl.
 */
public abstract class Notification {

    private int id;
    private String message;
    private Date dateEnvoi;
    private Etudiant etudiant;

    public Notification() {
    }

    public Notification(int id, String message, Date dateEnvoi) {
        this.id = id;
        this.message = message;
        this.dateEnvoi = dateEnvoi;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Date getDateEnvoi() {
        return dateEnvoi;
    }

    public void setDateEnvoi(Date dateEnvoi) {
        this.dateEnvoi = dateEnvoi;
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
            old.removeNotification(this);
        }
        if (x != null) {
            x.addNotification(this);
        }
    }

    public void envoyer() {
        throw new UnsupportedOperationException("Operation UML non implementee : Notification.envoyer");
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
            throw new IllegalStateException("Notification invalide : " + errors);
        }
    }

    @Override
    public String toString() {
        return "Notification{id=" + id + ", message=" + message + ", dateEnvoi=" + dateEnvoi + "}";
    }
}
