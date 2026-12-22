package ecole.formation;

import java.util.Date;

public final class SmokeTest {
    public static void main(String[] args) {
        Etudiant etudiant = EcoleFormationFactory.creerEtudiant(
            1, "Alice", "Martin", "0600000000");
        Paiement paiement = EcoleFormationFactory.creerPaiement(
            1, "PAY-001", 150.0f, new Date());
        etudiant.addPaiement(paiement);
        if (paiement.getEtudiant() != etudiant) {
            throw new AssertionError("L'association Etudiant-Paiement n'est pas bidirectionnelle");
        }

        etudiant.valider();
        paiement.valider();
        paiement.setMontant(50.0f);
        expectInvalid(paiement::valider, "MontantMinimum");

        Etudiant sansNom = EcoleFormationFactory.creerEtudiant(
            2, "", "Martin", "0600000000");
        expectInvalid(sansNom::valider, "NomObligatoire");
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
