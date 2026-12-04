
package travelplanner.service;

import travelplanner.model.RencanaPerjalanan;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RencanaPerjalananService {

    private List<RencanaPerjalanan> daftarRencana;

    public RencanaPerjalananService() {
        this.daftarRencana = new ArrayList<>();
    }

    // Menambahkan rencana perjalanan
    public void tambahRencana(RencanaPerjalanan rencana) {
        if (rencana == null) {
            throw new IllegalArgumentException(
                    "Rencana perjalanan tidak boleh kosong.");
        }

        daftarRencana.add(rencana);
    }

    // Mengambil seluruh daftar rencana perjalanan
    public List<RencanaPerjalanan> getDaftarRencana() {
        return Collections.unmodifiableList(daftarRencana);
    }

    // Mencari rencana perjalanan berdasarkan ID
    public RencanaPerjalanan cariRencana(String idPerjalanan) {
        if (idPerjalanan == null || idPerjalanan.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "ID perjalanan tidak boleh kosong.");
        }

        for (RencanaPerjalanan rencana : daftarRencana) {
            if (rencana.getIdPerjalanan().equals(idPerjalanan)) {
                return rencana;
            }
        }

        return null;
    }

    // Menghapus rencana perjalanan berdasarkan ID
    public boolean hapusRencana(String idPerjalanan) {
        RencanaPerjalanan rencana = cariRencana(idPerjalanan);

        if (rencana == null) {
            return false;
        }

        return daftarRencana.remove(rencana);
    }
}
