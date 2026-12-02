package ma.tp.patients.domain;

public class PatientInvalideException extends RuntimeException{
    public PatientInvalideException(String message){
        super(message);
    }

}
