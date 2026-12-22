package ecole.privee;

import java.util.Date;

public final class SmokeTest {
    public static void main(String[] args) {
        Etudiant etudiant = EcolePriveeFactory.creerEtudiant(
            1, "Alice", "Martin", "alice@example.com", "0600000000");
        Note note = EcolePriveeFactory.creerNote(1, 18.0f);
        etudiant.addNote(note);
        if (note.getEtudiant() != etudiant) {
            throw new AssertionError("L'association Etudiant-Note n'est pas bidirectionnelle");
        }

        Professeur professeur = EcolePriveeFactory.creerProfesseur(
            1, "Dupont", "Math");
        professeur.addNote(note);
        if (note.getProfesseur() != professeur) {
            throw new AssertionError("L'association Professeur-Note n'est pas bidirectionnelle");
        }

        etudiant.valider();
        professeur.valider();
        note.valider();
        note.setValeur(21.0f);
        expectInvalid(note::valider, "NoteMaximale");

        Etudiant sansNom = EcolePriveeFactory.creerEtudiant(
            2, "", "Martin", "sansnom@example.com", "0600000000");
        expectInvalid(sansNom::valider, "NomObligatoire");

        professeur.setMatiere("Histoire");
        expectInvalid(professeur::valider, "MatiereValide");

        Paiement paiement = EcolePriveeFactory.creerPaiement(
            1, "PAY-001", 50.0f, new Date());
        expectInvalid(paiement::valider, "MontantMinimum");
        paiement.setNumero("");
        expectInvalid(paiement::valider, "NumeroObligatoire");
    }

    private static void expectInvalid(Runnable validation, String expectedError) {
        try {
            validation.run();
        } catch (IllegalStateException exception) {
            if (exception.getMessage().contains(expectedError)) {
                return;
            }
            throw new AssertionError("Violation manquante: " + expectedError, exception);
        }
        throw new AssertionError("valider() n'a pas detecte " + expectedError);
    }
}
