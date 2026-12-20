package travelplanner.exporter;

import travelplanner.model.HariPerjalanan;
import travelplanner.model.ItemAgenda;
import travelplanner.model.RencanaPerjalanan;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class AgendaExporter {

    // Mengekspor semua agenda dari seluruh rencana perjalanan
    public void eksporSemuaAgendaKeTxt(
            List<RencanaPerjalanan> daftarRencana,
            String namaFile) throws IOException {

        if (daftarRencana == null || daftarRencana.isEmpty()) {
            throw new IllegalArgumentException(
                    "Belum ada rencana perjalanan untuk diekspor.");
        }

        validasiNamaFile(namaFile);

        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(namaFile))) {

            writer.write("=== SEMUA AGENDA PERJALANAN ===");
            writer.newLine();
            writer.newLine();

            boolean adaAgenda = false;

            for (RencanaPerjalanan rencana : daftarRencana) {

                writer.write("================================");
                writer.newLine();
                writer.write("ID Perjalanan: " + rencana.getIdPerjalanan());
                writer.newLine();
                writer.write("Nama Perjalanan: "
                        + rencana.getNamaPerjalanan());
                writer.newLine();
                writer.write("Tujuan: " + rencana.getTujuan());
                writer.newLine();
                writer.newLine();

                for (HariPerjalanan hari : rencana.getDaftarHari()) {

                    for (ItemAgenda agenda : hari.getDaftarAgenda()) {

                        adaAgenda = true;

                        tulisDetailAgenda(writer, agenda);
                    }
                }

                writer.newLine();
            }

            if (!adaAgenda) {
                writer.write("Belum ada agenda perjalanan.");
                writer.newLine();
            }

            writer.write("=== AKHIR DAFTAR AGENDA ===");
            writer.newLine();
        }
    }

    // Mengekspor agenda dari satu rencana perjalanan
    public void eksporAgendaTerpilihKeTxt(
            RencanaPerjalanan rencana,
            String namaFile) throws IOException {

        if (rencana == null) {
            throw new IllegalArgumentException(
                    "Rencana perjalanan tidak boleh kosong.");
        }

        validasiNamaFile(namaFile);

        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(namaFile))) {

            writer.write("=== DAFTAR AGENDA PERJALANAN ===");
            writer.newLine();
            writer.write("ID Perjalanan: " + rencana.getIdPerjalanan());
            writer.newLine();
            writer.write("Nama Perjalanan: "
                    + rencana.getNamaPerjalanan());
            writer.newLine();
            writer.write("Tujuan: " + rencana.getTujuan());
            writer.newLine();
            writer.newLine();

            boolean adaAgenda = false;

            for (HariPerjalanan hari : rencana.getDaftarHari()) {

                for (ItemAgenda agenda : hari.getDaftarAgenda()) {

                    adaAgenda = true;

                    tulisDetailAgenda(writer, agenda);
                }
            }

            if (!adaAgenda) {
                writer.write("Belum ada agenda perjalanan.");
                writer.newLine();
            }

            writer.write("=== AKHIR DAFTAR AGENDA ===");
            writer.newLine();
        }
    }

    // Menulis detail satu agenda
    private void tulisDetailAgenda(
            BufferedWriter writer,
            ItemAgenda agenda) throws IOException {

        writer.write("--------------------------------");
        writer.newLine();
        writer.write("ID Agenda: " + agenda.getIdAgenda());
        writer.newLine();
        writer.write("Judul: " + agenda.getJudul());
        writer.newLine();
        writer.write("Tanggal: " + agenda.getTanggal());
        writer.newLine();
        writer.write("Total Biaya: Rp"
                + agenda.hitungBiayaTotal());
        writer.newLine();
        writer.newLine();
    }

    // Memvalidasi nama file
    private void validasiNamaFile(String namaFile) {

        if (namaFile == null || namaFile.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Nama file tidak boleh kosong.");
        }
    }
}