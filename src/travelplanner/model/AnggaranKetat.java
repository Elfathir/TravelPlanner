package travelplanner.model;

public class AnggaranKetat extends AnggaranPerjalanan {
    public AnggaranKetat(double batasAnggaran) {
        super(batasAnggaran);
    }

    @Override
    public boolean evaluasiAnggaran(double totalPengeluaran) {
        return totalPengeluaran <= getBatasAnggaran();
    }
}