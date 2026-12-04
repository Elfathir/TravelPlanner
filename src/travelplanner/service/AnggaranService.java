
package travelplanner.service;

import travelplanner.model.RencanaPerjalanan;

public class AnggaranService {

    // Menghitung total pengeluaran perjalanan
    public double hitungTotalPengeluaran(
            RencanaPerjalanan rencana) {

        if (rencana == null) {
            throw new IllegalArgumentException(
                    "Rencana perjalanan tidak boleh kosong.");
        }

        return rencana.hitungTotalPengeluaran();
    }

    // Menghitung sisa anggaran perjalanan
    public double hitungSisaAnggaran(
            RencanaPerjalanan rencana) {

        if (rencana == null) {
            throw new IllegalArgumentException(
                    "Rencana perjalanan tidak boleh kosong.");
        }

        return rencana.hitungSisaAnggaran();
    }

    // Mengevaluasi apakah anggaran masih mencukupi
    public boolean evaluasiAnggaran(
            RencanaPerjalanan rencana) {

        if (rencana == null) {
            throw new IllegalArgumentException(
                    "Rencana perjalanan tidak boleh kosong.");
        }

        return rencana.evaluasiAnggaran();
    }
}
