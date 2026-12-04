package travelplanner.service;

import travelplanner.model.*;
import java.time.LocalDate;
import travelplanner.exception.InputAgendaTidakValidException;
import travelplanner.exception.RencanaPerjalananTidakValidException;

public class PengujianService {
    public static void main(String[] args) {

        System.out.println("=== PENGUJIAN SERVICE ===");

        LocalDate tanggal = LocalDate.of(2026, 12, 18);

        // Membuat objek agenda
        Transportasi transportasi = new Transportasi(
                "T001", "Tiket Kereta", tanggal,
                100000, "Kereta", 2
        );

        AkomodasiKegiatan akomodasi = new AkomodasiKegiatan(
                "A001", "Penginapan", tanggal,
                200000, "Hotel", 2, 50000
        );

        // Membuat hari perjalanan
        HariPerjalanan hari = new HariPerjalanan(
                tanggal, "Hari pertama perjalanan"
        );

        // 1. Menguji AgendaService
        AgendaService agendaService = new AgendaService();

        agendaService.tambahAgenda(hari, transportasi);
        agendaService.tambahAgenda(hari, akomodasi);

        System.out.println("Jumlah Agenda: " +
                agendaService.hitungJumlahAgenda(hari));

        System.out.println("Total Biaya Harian: Rp" +
                agendaService.hitungTotalBiaya(hari));

        // Membuat anggaran dan rencana perjalanan
        AnggaranKetat anggaran = new AnggaranKetat(1000000);

        RencanaPerjalanan rencana = new RencanaPerjalanan(
                "P001",
                "Liburan Akhir Tahun",
                "Yogyakarta",
                anggaran
        );

        rencana.tambahHari(hari);

        // 2. Menguji RencanaPerjalananService
        RencanaPerjalananService rencanaService =
                new RencanaPerjalananService();

        rencanaService.tambahRencana(rencana);

        System.out.println("Jumlah Rencana: " +
                rencanaService.getDaftarRencana().size());

        System.out.println("Pencarian Rencana Berhasil: " +
                (rencanaService.cariRencana("P001") != null));

        // 3. Menguji AnggaranService
        AnggaranService anggaranService = new AnggaranService();

        System.out.println("Total Pengeluaran: Rp" +
                anggaranService.hitungTotalPengeluaran(rencana));

        System.out.println("Sisa Anggaran: Rp" +
                anggaranService.hitungSisaAnggaran(rencana));

        System.out.println("Evaluasi Anggaran: " +
                anggaranService.evaluasiAnggaran(rencana));

        // 4. Menguji custom exception
        System.out.println("\n=== PENGUJIAN CUSTOM EXCEPTION ===");

        try {
            agendaService.tambahAgenda(hari, null);
        } catch (InputAgendaTidakValidException e) {
            System.out.println("Exception Agenda: " + e.getMessage());
        }

        try {
            rencanaService.tambahRencana(null);
        } catch (RencanaPerjalananTidakValidException e) {
            System.out.println("Exception Rencana: " + e.getMessage());
        }
    }
}