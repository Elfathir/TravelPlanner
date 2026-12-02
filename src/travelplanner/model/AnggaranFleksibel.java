package travelplanner.model;

public class AnggaranFleksibel extends AnggaranPerjalanan {
    private static final double TOLERANSI = 0.10;

    public AnggaranFleksibel(double batasAnggaran) {
        super(batasAnggaran);
    }

    @Override
    public boolean evaluasiAnggaran(double totalPengeluaran) {
        double batasMaksimal = getBatasAnggaran() * (1 + TOLERANSI);
        return totalPengeluaran <= batasMaksimal;
    }
}