package travelplanner.exception;

public class InputAgendaTidakValidException extends IllegalArgumentException {
    private static final long serialVersionUID = 1L;

    public InputAgendaTidakValidException(String pesan) {
        super(pesan);
    }
}