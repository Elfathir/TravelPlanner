package travelplanner.exporter;

import travelplanner.model.HariPerjalanan;
import travelplanner.model.ItemAgenda;
import travelplanner.model.RencanaPerjalanan;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

public class RencanaPerjalananExporter {
    public void eksporKeTxt(RencanaPerjalanan rencana, String namaFile) throws IOException {

        if (rencana == null) {
            throw new IllegalArgumentException(
                    "Rencana perjalanan tidak boleh kosong.");
        }

        if (namaFile == null || namaFile.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Nama file tidak boleh kosong.");
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(namaFile))) {

            writer.write("=== RINGKASAN RENCANA PERJALANAN ===");
            writer.newLine();
            writer.write("ID: " + rencana.getIdPerjalanan());
            writer.newLine();
            writer.write("Nama: " + rencana.getNamaPerjalanan());
            writer.newLine();
            writer.write("Tujuan: " + rencana.getTujuan());
            writer.newLine();
            writer.write("Total Pengeluaran: Rp"
                    + rencana.hitungTotalPengeluaran());
            writer.newLine();
            writer.write("Sisa Anggaran: Rp"
                    + rencana.hitungSisaAnggaran());
            writer.newLine();
            writer.write("Status Anggaran: "
                    + (rencana.evaluasiAnggaran()
                    ? "Mencukupi" : "Tidak Mencukupi"));
            writer.newLine();

            writer.newLine();
            writer.write("=== DAFTAR AGENDA ===");
            writer.newLine();

            for (HariPerjalanan hari : rencana.getDaftarHari()) {
                writer.write("Tanggal: " + hari.getTanggal());
                writer.newLine();

                for (ItemAgenda agenda : hari.getDaftarAgenda()) {
                    writer.write("- " + agenda.getJudul()
                            + " | Biaya: Rp"
                            + agenda.hitungBiayaTotal());
                    writer.newLine();
                }

                writer.newLine();
            }
        }
    }
}