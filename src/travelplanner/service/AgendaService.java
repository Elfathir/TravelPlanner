package travelplanner.service;

import travelplanner.model.RencanaPerjalanan;
import java.time.LocalDate;
import travelplanner.model.HariPerjalanan;
import travelplanner.model.ItemAgenda;
import travelplanner.exception.InputAgendaTidakValidException;

public class AgendaService {

    // Menambahkan agenda ke hari perjalanan
    public void tambahAgenda(
            HariPerjalanan hari, ItemAgenda agenda) {

        if (hari == null) {
            throw new IllegalArgumentException(
                    "Hari perjalanan tidak boleh kosong.");
        }

        if (agenda == null) {
            throw new InputAgendaTidakValidException(
                    "Agenda tidak boleh kosong.");
        }

        hari.tambahAgenda(agenda);
    }

    // Menghitung total biaya dalam satu hari
    public double hitungTotalBiaya(HariPerjalanan hari) {

        if (hari == null) {
            throw new IllegalArgumentException(
                    "Hari perjalanan tidak boleh kosong.");
        }

        return hari.hitungTotalBiayaHarian();
    }

    // Mengambil jumlah agenda dalam satu hari
    public int hitungJumlahAgenda(HariPerjalanan hari) {
        if (hari == null) {
            throw new IllegalArgumentException(
                    "Hari perjalanan tidak boleh kosong.");
        }
        return hari.getDaftarAgenda().size();
    }

    // TAMBAHKAN METHOD BARU DI SINI
    public void tambahAgenda(
            RencanaPerjalanan rencana, ItemAgenda agenda) {

        if (rencana == null) {
            throw new IllegalArgumentException(
                    "Rencana perjalanan tidak boleh kosong.");
        }

        if (agenda == null) {
            throw new InputAgendaTidakValidException(
                    "Agenda tidak boleh kosong.");
        }

        // Memeriksa ID agenda agar tidak duplikat.
        for (HariPerjalanan hari : rencana.getDaftarHari()) {
            for (ItemAgenda item : hari.getDaftarAgenda()) {
                if (item.getIdAgenda().equals(agenda.getIdAgenda())) {
                    throw new InputAgendaTidakValidException(
                            "ID agenda sudah digunakan.");
                }
            }
        }

        // Mencari hari dengan tanggal yang sama.
        LocalDate tanggal = agenda.getTanggal();
        HariPerjalanan hariTujuan = null;

        for (HariPerjalanan hari : rencana.getDaftarHari()) {
            if (hari.getTanggal().equals(tanggal)) {
                hariTujuan = hari;
                break;
            }
        }

        if (hariTujuan == null) {
            hariTujuan = new HariPerjalanan(tanggal, "");
            tambahAgenda(hariTujuan, agenda);
            rencana.tambahHari(hariTujuan);
        } else {
            tambahAgenda(hariTujuan, agenda);
        }
    }
}