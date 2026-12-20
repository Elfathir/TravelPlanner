package travelplanner.service;

import travelplanner.model.RencanaPerjalanan;
import java.time.LocalDate;
import java.util.List;
import travelplanner.model.HariPerjalanan;
import travelplanner.model.ItemAgenda;
import travelplanner.exception.InputAgendaTidakValidException;

public class AgendaService {

    // Membuat ID agenda otomatis
    public String buatIdAgendaOtomatis(
            List<RencanaPerjalanan> daftarRencana) {

        int nomorTerbesar = 0;

        if (daftarRencana == null) {
            return "AG001";
        }

        for (RencanaPerjalanan rencana : daftarRencana) {

            for (HariPerjalanan hari : rencana.getDaftarHari()) {

                for (ItemAgenda agenda : hari.getDaftarAgenda()) {

                    String id = agenda.getIdAgenda();

                    if (id != null && id.matches("AG\\d+")) {

                        int nomor = Integer.parseInt(
                                id.substring(2)
                        );

                        if (nomor > nomorTerbesar) {
                            nomorTerbesar = nomor;
                        }
                    }
                }
            }
        }

        return String.format("AG%03d", nomorTerbesar + 1);
    }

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

    // Menambahkan agenda ke rencana perjalanan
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


    // Menghapus agenda dari rencana perjalanan
    public boolean hapusAgenda(
            RencanaPerjalanan rencana, String idAgenda) {

        if (rencana == null) {
            throw new IllegalArgumentException(
                    "Rencana perjalanan tidak boleh kosong.");
        }

        if (idAgenda == null || idAgenda.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "ID agenda tidak boleh kosong.");
        }

        for (HariPerjalanan hari : rencana.getDaftarHari()) {
            if (hari.hapusAgenda(idAgenda)) {
                return true;
            }
        }

        return false;
    }

    // Mengubah agenda, termasuk jika tanggalnya berubah
    public boolean perbaruiAgenda(
            RencanaPerjalanan rencana,
            String idAgendaLama,
            ItemAgenda agendaBaru) {

        if (rencana == null || agendaBaru == null) {
            throw new IllegalArgumentException(
                    "Data rencana atau agenda tidak boleh kosong.");
        }

        if (idAgendaLama == null || idAgendaLama.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "ID agenda tidak valid.");
        }

        // Memastikan ID agenda tetap sama
        if (!idAgendaLama.equals(agendaBaru.getIdAgenda())) {
            throw new IllegalArgumentException(
                    "ID agenda tidak boleh berubah.");
        }

        HariPerjalanan hariLama = null;

        for (HariPerjalanan hari : rencana.getDaftarHari()) {
            for (ItemAgenda item : hari.getDaftarAgenda()) {
                if (item.getIdAgenda().equals(idAgendaLama)) {
                    hariLama = hari;
                    break;
                }
            }

            if (hariLama != null) {
                break;
            }
        }

        if (hariLama == null) {
            return false;
        }

        // Menghapus agenda dari tanggal sebelumnya
        hariLama.hapusAgenda(idAgendaLama);

        // Mencari hari dengan tanggal yang baru
        HariPerjalanan hariBaru = null;

        for (HariPerjalanan hari : rencana.getDaftarHari()) {
            if (hari.getTanggal().equals(agendaBaru.getTanggal())) {
                hariBaru = hari;
                break;
            }
        }

        // Jika tanggal baru belum ada, buat hari baru
        if (hariBaru == null) {
            hariBaru = new HariPerjalanan(
                    agendaBaru.getTanggal(), "");
            rencana.tambahHari(hariBaru);
        }

        hariBaru.tambahAgenda(agendaBaru);

        return true;
    }

    public boolean pindahkanAtauPerbaruiAgenda(
            RencanaPerjalanan rencanaLama,
            RencanaPerjalanan rencanaTujuan,
            String idAgendaLama,
            ItemAgenda agendaBaru) {

        if (rencanaLama == null || rencanaTujuan == null
                || agendaBaru == null || idAgendaLama == null) {

            throw new IllegalArgumentException(
                    "Data perjalanan dan agenda tidak boleh kosong."
            );
        }

        HariPerjalanan hariLamaDitemukan = null;

        // Cari agenda pada rencana perjalanan lama
        for (HariPerjalanan hari : rencanaLama.getDaftarHari()) {

            for (ItemAgenda item : hari.getDaftarAgenda()) {

                if (item.getIdAgenda().equals(idAgendaLama)) {
                    hariLamaDitemukan = hari;
                    break;
                }
            }

            if (hariLamaDitemukan != null) {
                break;
            }
        }

        if (hariLamaDitemukan == null) {
            return false;
        }

        // Pastikan ID agenda tidak bentrok pada tujuan
        if (rencanaLama != rencanaTujuan) {

            for (HariPerjalanan hari : rencanaTujuan.getDaftarHari()) {
                for (ItemAgenda item : hari.getDaftarAgenda()) {

                    if (item.getIdAgenda().equals(
                            agendaBaru.getIdAgenda())) {

                        throw new IllegalArgumentException(
                                "ID agenda sudah digunakan pada perjalanan tujuan."
                        );
                    }
                }
            }
        }

        // Hapus agenda dari perjalanan lama
        boolean berhasilHapus =
                hariLamaDitemukan.hapusAgenda(idAgendaLama);

        if (!berhasilHapus) {
            return false;
        }

        // Masukkan agenda ke perjalanan tujuan
        tambahAgenda(rencanaTujuan, agendaBaru);

        return true;
    }
}