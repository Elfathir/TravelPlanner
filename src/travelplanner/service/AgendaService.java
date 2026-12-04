
package travelplanner.service;

import travelplanner.model.HariPerjalanan;
import travelplanner.model.ItemAgenda;

public class AgendaService {

    // Menambahkan agenda ke hari perjalanan
    public void tambahAgenda(
            HariPerjalanan hari, ItemAgenda agenda) {

        if (hari == null) {
            throw new IllegalArgumentException(
                    "Hari perjalanan tidak boleh kosong.");
        }

        if (agenda == null) {
            throw new IllegalArgumentException(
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
}
