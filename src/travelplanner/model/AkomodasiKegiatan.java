package travelplanner.model;

import java.time.LocalDate;

public class AkomodasiKegiatan extends ItemAgenda {
    private String kategori;
    private int jumlahMalamAtauOrang;
    private double biayaTambahan;

    public AkomodasiKegiatan(String idAgenda, String judul, LocalDate tanggal, double estimasiBiayaDasar, String kategori, int jumlahMalamAtauOrang, double biayaTambahan) {
        super(idAgenda, judul, tanggal, estimasiBiayaDasar);
        setKategori(kategori);
        setJumlahMalamAtauOrang(jumlahMalamAtauOrang);
        setBiayaTambahan(biayaTambahan);
    }

    @Override
    public double hitungBiayaTotal() {
        return (getEstimasiBiayaDasar() * jumlahMalamAtauOrang) + biayaTambahan;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        if (kategori == null || kategori.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Kategori tidak boleh kosong.");
        }
        this.kategori = kategori;
    }

    public int getJumlahMalamAtauOrang() {
        return jumlahMalamAtauOrang;
    }

    public void setJumlahMalamAtauOrang(int jumlahMalamAtauOrang) {
        if (jumlahMalamAtauOrang <= 0) {
            throw new IllegalArgumentException(
                    "Jumlah harus lebih dari 0.");
        }
        this.jumlahMalamAtauOrang = jumlahMalamAtauOrang;
    }

    public double getBiayaTambahan() {
        return biayaTambahan;
    }

    public void setBiayaTambahan(double biayaTambahan) {
        if (!Double.isFinite(biayaTambahan) || biayaTambahan < 0) {
            throw new IllegalArgumentException(
                    "Biaya tambahan tidak valid.");
        }
        this.biayaTambahan = biayaTambahan;
    }
}
