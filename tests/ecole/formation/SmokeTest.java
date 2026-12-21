package ecole.formation;

import java.util.Date;

public final class SmokeTest {
    public static void main(String[] args) {
        Etudiant etudiant = EcoleFormationFactory.creerEtudiant(1, "Alice", "Martin");
        Paiment paiment = EcoleFormationFactory.creerPaiment(1, 150.0f, new Date());
        etudiant.addPaiment(paiment);
        if (paiment.getEtudiant() != etudiant) {
            throw new AssertionError("L'association Etudiant-Paiment n'est pas bidirectionnelle");
        }
        Paiment lieDepuisPaiment = EcoleFormationFactory.creerPaiment(2, 175.0f, new Date());
        lieDepuisPaiment.setEtudiant(etudiant);
        if (!etudiant.getPaiments().contains(lieDepuisPaiment)) {
            throw new AssertionError("La relation inverse Etudiant-Paiment n'est pas synchronisee");
        }
        etudiant.valider();
        paiment.valider();

        Etudiant sansNom = EcoleFormationFactory.creerEtudiant(2, "", "Martin");
        expectInvalid(sansNom::valider, "NomObligatoire");

        paiment.setMontant(50.0f);
        expectInvalid(paiment::valider, "MontantMinimum");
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
