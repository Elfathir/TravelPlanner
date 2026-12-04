package travelplanner.exception;

public class RencanaPerjalananTidakValidException extends IllegalArgumentException {
    private static final long serialVersionUID = 1L;

    public RencanaPerjalananTidakValidException(String pesan) {
        super(pesan);
    }
}