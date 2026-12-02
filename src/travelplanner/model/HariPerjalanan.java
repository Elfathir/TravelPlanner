package travelplanner.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HariPerjalanan {
    private LocalDate tanggal;
    private String catatanHari;
    private List<ItemAgenda> daftarAgenda;

    public HariPerjalanan(LocalDate tanggal, String catatanHari) {
        setTanggal(tanggal);
        setCatatanHari(catatanHari);
        this.daftarAgenda = new ArrayList<>();
    }

    public void tambahAgenda(ItemAgenda agenda) {
        if (agenda == null) {
            throw new IllegalArgumentException(
                    "Agenda tidak boleh kosong.");
        }
        daftarAgenda.add(agenda);
    }

    public double hitungTotalBiayaHarian() {
        double total = 0;
        for (ItemAgenda agenda : daftarAgenda) {
            total += agenda.hitungBiayaTotal();
        }
        return total;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        if (tanggal == null) {
            throw new IllegalArgumentException(
                    "Tanggal tidak boleh kosong.");
        }
        this.tanggal = tanggal;
    }

    public String getCatatanHari() {
        return catatanHari;
    }

    public void setCatatanHari(String catatanHari) {
        this.catatanHari = catatanHari;
    }

    public List<ItemAgenda> getDaftarAgenda() {
        return Collections.unmodifiableList(daftarAgenda);
    }
}