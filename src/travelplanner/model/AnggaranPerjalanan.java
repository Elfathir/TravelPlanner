package travelplanner.model;

public abstract class AnggaranPerjalanan {
    private double batasAnggaran;

    public AnggaranPerjalanan(double batasAnggaran) {
        setBatasAnggaran(batasAnggaran);
    }

    public abstract boolean evaluasiAnggaran(double totalPengeluaran);

    public double hitungSisaAnggaran(double totalPengeluaran) {
        return batasAnggaran - totalPengeluaran;
    }

    public double getBatasAnggaran() {
        return batasAnggaran;
    }

    public void setBatasAnggaran(double batasAnggaran) {
        if (!Double.isFinite(batasAnggaran) || batasAnggaran < 0) {
            throw new IllegalArgumentException(
                    "Batas anggaran tidak valid.");
        }
        this.batasAnggaran = batasAnggaran;
    }
}