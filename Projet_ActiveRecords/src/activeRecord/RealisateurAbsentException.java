package activeRecord;

public class RealisateurAbsentException extends Exception {

    public RealisateurAbsentException() {
        super("Le realisateur du film n'est pas present dans la table personne");
    }
}
