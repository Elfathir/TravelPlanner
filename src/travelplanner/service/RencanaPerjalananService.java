package travelplanner.service;

import travelplanner.model.RencanaPerjalanan;
import travelplanner.repository.RencanaPerjalananRepository;
import travelplanner.exception.RencanaPerjalananTidakValidException;

import java.util.List;

public class RencanaPerjalananService {

    private final RencanaPerjalananRepository repository;

    public RencanaPerjalananService() {
        this.repository = new RencanaPerjalananRepository();
    }

    // Membuat ID perjalanan otomatis dengan format RP001, RP002, dan seterusnya
    public String buatIdPerjalananOtomatis() {
        int nomorTerbesar = 0;

        for (RencanaPerjalanan rencana : repository.ambilSemua()) {
            String id = rencana.getIdPerjalanan();

            if (id != null && id.matches("RP\\d+")) {
                int nomor = Integer.parseInt(id.substring(2));
                if (nomor > nomorTerbesar) {
                    nomorTerbesar = nomor;
                }
            }
        }

        return String.format("RP%03d", nomorTerbesar + 1);
    }

    // Menambahkan rencana perjalanan
    public void tambahRencana(RencanaPerjalanan rencana) {
        if (rencana == null) {
            throw new RencanaPerjalananTidakValidException(
                    "Rencana perjalanan tidak boleh kosong.");
        }

        if (repository.cariBerdasarkanId(
                rencana.getIdPerjalanan()) != null) {
            throw new RencanaPerjalananTidakValidException(
                    "ID perjalanan sudah digunakan.");
        }

        repository.simpan(rencana);
    }

    // Mengambil seluruh daftar rencana perjalanan
    public List<RencanaPerjalanan> getDaftarRencana() {
        return repository.ambilSemua();
    }

    // Mencari rencana perjalanan berdasarkan ID
    public RencanaPerjalanan cariRencana(String idPerjalanan) {
        if (idPerjalanan == null
                || idPerjalanan.trim().isEmpty()) {
            throw new RencanaPerjalananTidakValidException(
                    "ID perjalanan tidak boleh kosong.");
        }

        return repository.cariBerdasarkanId(idPerjalanan);
    }

    // Menghapus rencana perjalanan berdasarkan ID
    public boolean hapusRencana(String idPerjalanan) {
        if (idPerjalanan == null
                || idPerjalanan.trim().isEmpty()) {
            throw new RencanaPerjalananTidakValidException(
                    "ID perjalanan tidak boleh kosong.");
        }

        return repository.hapus(idPerjalanan);
    }
}