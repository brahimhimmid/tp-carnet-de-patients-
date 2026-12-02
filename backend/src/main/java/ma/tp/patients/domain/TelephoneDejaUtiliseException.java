package ma.tp.patients.domain;

/** Deux patients ne peuvent pas avoir le même numéro de téléphone. */
public class TelephoneDejaUtiliseException extends RuntimeException {
    public TelephoneDejaUtiliseException(String telephone) {
        super("Un patient utilise déjà le numéro " + telephone + ".");
    }
}
