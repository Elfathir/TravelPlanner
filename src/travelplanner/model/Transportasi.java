package travelplanner.model;

import java.time.LocalDate;

public class Transportasi extends ItemAgenda {
    private String jenisTransportasi;
    private int jumlahTiket;

    public Transportasi(String idAgenda, String judul, LocalDate tanggal, double estimasiBiayaDasar, String jenisTransportasi, int jumlahTiket) {
        super(idAgenda, judul, tanggal, estimasiBiayaDasar);
        setJenisTransportasi(jenisTransportasi);
        setJumlahTiket(jumlahTiket);
    }

    @Override
    public double hitungBiayaTotal() {
        return getEstimasiBiayaDasar() * jumlahTiket;
    }

    public String getJenisTransportasi() {
        return jenisTransportasi;
    }

    public void setJenisTransportasi(String jenisTransportasi) {
        if (jenisTransportasi == null || jenisTransportasi.trim().isEmpty()) {
            throw new IllegalArgumentException("Jenis transportasi tidak boleh kosong.");
        }
        this.jenisTransportasi = jenisTransportasi;
    }

    public int getJumlahTiket() {
        return jumlahTiket;
    }

    public void setJumlahTiket(int jumlahTiket) {
        if (jumlahTiket <= 0) {
            throw new IllegalArgumentException("Jumlah tiket harus lebih dari 0.");
        }
        this.jumlahTiket = jumlahTiket;
    }
}

