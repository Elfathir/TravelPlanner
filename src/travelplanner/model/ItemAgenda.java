package travelplanner.model;

import java.time.LocalDate;

public abstract class ItemAgenda {
    private String idAgenda;
    private String judul;
    private LocalDate tanggal;
    private double estimasiBiayaDasar;

    public ItemAgenda(String idAgenda, String judul, LocalDate tanggal, double estimasiBiayaDasar) {
        setIdAgenda(idAgenda);
        setJudul(judul);
        setTanggal(tanggal);
        setEstimasiBiayaDasar(estimasiBiayaDasar);
    }

    // Method abstrak untuk menghitung biaya
    public abstract double hitungBiayaTotal();

    public String getIdAgenda() {
        return idAgenda;
    }

    public void setIdAgenda(String idAgenda) {
        if (idAgenda == null || idAgenda.trim().isEmpty()) {
            throw new IllegalArgumentException("ID agenda tidak boleh kosong.");
        }
        this.idAgenda = idAgenda;
    }

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        if (judul == null || judul.trim().isEmpty()) {
            throw new IllegalArgumentException("Judul tidak boleh kosong.");
        }
        this.judul = judul;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal tidak boleh kosong.");
        }
        this.tanggal = tanggal;
    }

    public double getEstimasiBiayaDasar() {
        return estimasiBiayaDasar;
    }

    public void setEstimasiBiayaDasar(double estimasiBiayaDasar) {
        if (!Double.isFinite(estimasiBiayaDasar) || estimasiBiayaDasar < 0) {
            throw new IllegalArgumentException("Biaya tidak boleh negatif atau tidak valid.");
        }
        this.estimasiBiayaDasar = estimasiBiayaDasar;
    }
}