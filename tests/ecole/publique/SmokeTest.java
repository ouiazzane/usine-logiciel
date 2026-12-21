package ecole.publique;

public final class SmokeTest {
    public static void main(String[] args) {
        Etudiant etudiant = EcolePubliqueFactory.creerEtudiant(1, "Alice", "Martin");
        Note note = EcolePubliqueFactory.creerNote(1, 18.0f);
        etudiant.addNote(note);
        if (note.getEtudiant() != etudiant) {
            throw new AssertionError("L'association Etudiant-Note n'est pas bidirectionnelle");
        }
        Note lieeDepuisLaNote = EcolePubliqueFactory.creerNote(2, 15.0f);
        lieeDepuisLaNote.setEtudiant(etudiant);
        if (!etudiant.getNotes().contains(lieeDepuisLaNote)) {
            throw new AssertionError("La relation inverse Etudiant-Note n'est pas synchronisee");
        }

        etudiant.valider();
        note.valider();
        note.setValeur(21.0f);
        expectInvalid(note::valider, "NoteMaximale");

        Etudiant sansNom = EcolePubliqueFactory.creerEtudiant(2, "", "Martin");
        expectInvalid(sansNom::valider, "NomObligatoire");

        Professeur professeur = EcolePubliqueFactory.creerProfesseur(1, "Dupont", "Math");
        professeur.setNote(note);
        if (!note.getProfesseurs().contains(professeur)) {
            throw new AssertionError("L'association Note-Professeur n'est pas bidirectionnelle");
        }
        professeur.valider();
        professeur.setMatiere("Histoire");
        expectInvalid(professeur::valider, "MatiereValide");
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
