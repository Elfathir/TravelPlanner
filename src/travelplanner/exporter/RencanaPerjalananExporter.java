package travelplanner.exporter;

import travelplanner.model.HariPerjalanan;
import travelplanner.model.ItemAgenda;
import travelplanner.model.RencanaPerjalanan;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class RencanaPerjalananExporter {

    // Ekspor satu rencana perjalanan
    public void eksporKeTxt(
            RencanaPerjalanan rencana,
            String namaFile
    ) throws IOException {

        if (rencana == null) {
            throw new IllegalArgumentException(
                    "Rencana perjalanan tidak boleh kosong."
            );
        }

        validasiNamaFile(namaFile);

        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(namaFile))) {

            tulisDetailRencana(writer, rencana);
        }
    }

    // Ekspor semua rencana perjalanan
    public void eksporSemuaKeTxt(
            List<RencanaPerjalanan> daftarRencana,
            String namaFile
    ) throws IOException {

        if (daftarRencana == null || daftarRencana.isEmpty()) {
            throw new IllegalArgumentException(
                    "Daftar rencana perjalanan masih kosong."
            );
        }

        validasiNamaFile(namaFile);

        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(namaFile))) {

            writer.write("=== SEMUA RENCANA PERJALANAN ===");
            writer.newLine();
            writer.newLine();

            for (int i = 0; i < daftarRencana.size(); i++) {

                RencanaPerjalanan rencana = daftarRencana.get(i);

                if (rencana == null) {
                    continue;
                }

                writer.write("DATA RENCANA KE-" + (i + 1));
                writer.newLine();

                tulisDetailRencana(writer, rencana);

                writer.newLine();
                writer.write("----------------------------------------");
                writer.newLine();
                writer.newLine();
            }
        }
    }

    // Menulis detail rencana perjalanan
    private void tulisDetailRencana(
            BufferedWriter writer,
            RencanaPerjalanan rencana
    ) throws IOException {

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

    // Validasi nama file
    private void validasiNamaFile(String namaFile) {

        if (namaFile == null || namaFile.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Nama file tidak boleh kosong."
            );
        }
    }
}