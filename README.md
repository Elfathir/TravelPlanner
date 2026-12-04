# ✈️ TravelPlanner

Aplikasi desktop berbasis Java untuk membantu pengguna merencanakan perjalanan, mengelola agenda, dan memantau anggaran perjalanan.

<p align="center">
  <img src="./dashboard-travelplanner.png" alt="Dashboard TravelPlanner" width="800">
</p>


## 📌 Tentang Proyek

TravelPlanner merupakan aplikasi perencanaan perjalanan yang dikembangkan menggunakan Java dan Java Swing. Aplikasi ini menerapkan konsep Object-Oriented Programming (OOP), seperti encapsulation, inheritance, abstraction, dan polymorphism.

## ✨ Fitur Utama

- **Dashboard:** Menampilkan ringkasan informasi perjalanan.
- **Rencana Perjalanan:** Membuat, melihat, dan mengelola rencana perjalanan.
- **Agenda Perjalanan:** Menambahkan agenda transportasi dan akomodasi.
- **Pengelolaan Anggaran:** Menghitung total pengeluaran dan sisa anggaran.
- **Evaluasi Anggaran:** Memeriksa kecukupan anggaran dengan dua jenis kebijakan.
- **Ekspor TXT:** Menyimpan ringkasan rencana perjalanan beserta daftar agenda ke file TXT.

## 🛠️ Teknologi

- Java
- Java Swing
- IntelliJ IDEA
- Git dan GitHub

## 📂 Struktur Proyek

```text
src/
└── travelplanner/
    ├── model/
    ├── service/
    ├── repository/
    ├── exception/
    ├── exporter/
    └── view/
```

## ▶️ Cara Menjalankan

1. Clone repositori ini.
2. Buka proyek menggunakan IntelliJ IDEA.
3. Pastikan JDK sudah terpasang.
4. Buka `src/travelplanner/view/Main.java`.
5. Jalankan method `main()`.

## 💾 Penyimpanan Data

Aplikasi saat ini menggunakan penyimpanan sementara berbasis koleksi Java (*in-memory*). Data tidak dipertahankan setelah aplikasi ditutup.

## 👥 Tim Pengembang

Proyek ini dikembangkan secara kolaboratif oleh tiga anggota dengan pembagian tanggung jawab pada bagian Model dan OOP, Service dan pengolahan data, serta GUI.

---

<p align="center">
  <b>TravelPlanner — Plan Your Journey, Manage Your Budget.</b>
</p>
