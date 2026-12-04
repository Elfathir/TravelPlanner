package travelplanner.model;

import java.time.LocalDate;

public class PengujianModelPertama {
    public static void main(String[] args) {
        LocalDate tanggal = LocalDate.of(2026, 12, 18);

        // Menguji biaya transportasi
        Transportasi transportasi = new Transportasi("T001", "Tiket Kereta", tanggal, 100000, "Kereta", 2
        );

        System.out.println("Biaya Transportasi: Rp" + transportasi.hitungBiayaTotal());

        // Menguji biaya akomodasi
        AkomodasiKegiatan akomodasi = new AkomodasiKegiatan("A001", "Penginapan", tanggal, 200000, "Hotel", 2, 50000
        );

        System.out.println("Biaya Akomodasi: Rp" + akomodasi.hitungBiayaTotal());

        // Menguji anggaran ketat
        AnggaranKetat anggaranKetat = new AnggaranKetat(500000);

        // Menguji anggaran fleksibel
        AnggaranFleksibel anggaranFleksibel = new AnggaranFleksibel(500000);

        double totalPengeluaran = 450000;

        System.out.println("Anggaran Ketat: " + anggaranKetat.evaluasiAnggaran(totalPengeluaran));
        System.out.println("Anggaran Fleksibel: " + anggaranFleksibel.evaluasiAnggaran(totalPengeluaran));
    }
}