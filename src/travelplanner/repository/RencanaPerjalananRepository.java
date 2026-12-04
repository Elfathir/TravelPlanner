package travelplanner.repository;

import travelplanner.model.RencanaPerjalanan;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RencanaPerjalananRepository {
    private final List<RencanaPerjalanan> daftarRencana = new ArrayList<>();

    // Menyimpan rencana perjalanan
    public void simpan(RencanaPerjalanan rencana) {
        if (rencana == null) {
            throw new IllegalArgumentException(
                    "Rencana perjalanan tidak boleh kosong.");
        }

        if (cariBerdasarkanId(rencana.getIdPerjalanan()) != null) {
            throw new IllegalArgumentException(
                    "ID perjalanan sudah digunakan.");
        }
        daftarRencana.add(rencana);
    }

    // Mengambil seluruh rencana perjalanan
    public List<RencanaPerjalanan> ambilSemua() {
        return Collections.unmodifiableList(daftarRencana);
    }

    // Mencari rencana perjalanan berdasarkan ID
    public RencanaPerjalanan cariBerdasarkanId(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }

        for (RencanaPerjalanan rencana : daftarRencana) {
            if (rencana.getIdPerjalanan()
                    .equalsIgnoreCase(id.trim())) {
                return rencana;
            }
        }
        return null;
    }

    // Menghapus rencana perjalanan berdasarkan ID
    public boolean hapus(String id) {
        RencanaPerjalanan rencana = cariBerdasarkanId(id);

        if (rencana == null) {
            return false;
        }

        return daftarRencana.remove(rencana);
    }
}