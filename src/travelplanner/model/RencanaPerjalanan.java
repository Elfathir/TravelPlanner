package travelplanner.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RencanaPerjalanan {
    private String idPerjalanan;
    private String namaPerjalanan;
    private String tujuan;
    private AnggaranPerjalanan anggaran;
    private List<HariPerjalanan> daftarHari;

    public RencanaPerjalanan(String idPerjalanan, String namaPerjalanan, String tujuan, AnggaranPerjalanan anggaran) {
        setIdPerjalanan(idPerjalanan);
        setNamaPerjalanan(namaPerjalanan);
        setTujuan(tujuan);
        setAnggaran(anggaran);
        this.daftarHari = new ArrayList<>();
    }

    public void tambahHari(HariPerjalanan hari) {
        if (hari == null) {
            throw new IllegalArgumentException(
                    "Hari perjalanan tidak boleh kosong.");
        }
        daftarHari.add(hari);
    }

    public double hitungTotalPengeluaran() {
        double total = 0;
        for (HariPerjalanan hari : daftarHari) {
            total += hari.hitungTotalBiayaHarian();
        }
        return total;
    }

    public double hitungSisaAnggaran() {
        return anggaran.hitungSisaAnggaran(
                hitungTotalPengeluaran()
        );
    }

    public boolean evaluasiAnggaran() {
        return anggaran.evaluasiAnggaran(
                hitungTotalPengeluaran()
        );
    }

    public String getIdPerjalanan() {
        return idPerjalanan;
    }

    public void setIdPerjalanan(String idPerjalanan) {
        if (idPerjalanan == null || idPerjalanan.trim().isEmpty()) {
            throw new IllegalArgumentException("ID perjalanan tidak boleh kosong.");
        }
        this.idPerjalanan = idPerjalanan;
    }

    public String getNamaPerjalanan() {
        return namaPerjalanan;
    }

    public void setNamaPerjalanan(String namaPerjalanan) {
        if (namaPerjalanan == null || namaPerjalanan.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama perjalanan tidak boleh kosong.");
        }
        this.namaPerjalanan = namaPerjalanan;
    }

    public String getTujuan() {
        return tujuan;
    }

    public void setTujuan(String tujuan) {
        if (tujuan == null || tujuan.trim().isEmpty()) {
            throw new IllegalArgumentException("Tujuan tidak boleh kosong.");
        }
        this.tujuan = tujuan;
    }

    public AnggaranPerjalanan getAnggaran() {
        return anggaran;
    }

    public void setAnggaran(AnggaranPerjalanan anggaran) {
        if (anggaran == null) {
            throw new IllegalArgumentException("Anggaran tidak boleh kosong.");
        }
        this.anggaran = anggaran;
    }

    public List<HariPerjalanan> getDaftarHari() {
        return Collections.unmodifiableList(daftarHari);
    }
}