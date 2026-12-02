# Class Diagram - Travel Planner

## Diagram Kelas

```mermaid
classDiagram
    class ItemAgenda {
        <<abstract>>
        -String idAgenda
        -String judul
        -LocalDate tanggal
        -double estimasiBiayaDasar
        +hitungBiayaTotal() double
    }

    class Transportasi {
        -String jenisTransportasi
        -int jumlahTiket
        +hitungBiayaTotal() double
    }

    class AkomodasiKegiatan {
        -String kategori
        -int jumlahMalamAtauOrang
        -double biayaTambahan
        +hitungBiayaTotal() double
    }

    class AnggaranPerjalanan {
        <<abstract>>
        -double batasAnggaran
        +evaluasiAnggaran(double) boolean
        +hitungSisaAnggaran(double) double
    }

    class AnggaranKetat {
        +evaluasiAnggaran(double) boolean
    }

    class AnggaranFleksibel {
        -double TOLERANSI
        +evaluasiAnggaran(double) boolean
    }

    class HariPerjalanan {
        -LocalDate tanggal
        -String catatanHari
        -List~ItemAgenda~ daftarAgenda
        +tambahAgenda(ItemAgenda) void
        +hitungTotalBiayaHarian() double
    }

    class RencanaPerjalanan {
        -String idPerjalanan
        -String namaPerjalanan
        -String tujuan
        -AnggaranPerjalanan anggaran
        -List~HariPerjalanan~ daftarHari
        +tambahHari(HariPerjalanan) void
        +hitungTotalPengeluaran() double
        +hitungSisaAnggaran() double
        +evaluasiAnggaran() boolean
    }

    ItemAgenda <|-- Transportasi : IS-A
    ItemAgenda <|-- AkomodasiKegiatan : IS-A
    AnggaranPerjalanan <|-- AnggaranKetat : IS-A
    AnggaranPerjalanan <|-- AnggaranFleksibel : IS-A
    HariPerjalanan o-- ItemAgenda : HAS-A
    RencanaPerjalanan *-- HariPerjalanan : HAS-A
    RencanaPerjalanan --> AnggaranPerjalanan : HAS-A
```

## Hubungan dan Prinsip OOP

1. **Inheritance:** Transportasi dan AkomodasiKegiatan mewarisi ItemAgenda. AnggaranKetat dan AnggaranFleksibel mewarisi AnggaranPerjalanan.
2. **Encapsulation:** Atribut dibuat private dan diakses melalui Getter dan Setter.
3. **Abstraction:** Menggunakan kelas abstrak dan method abstrak.
4. **Polymorphism:** Method hitungBiayaTotal() dan evaluasiAnggaran() memiliki implementasi berbeda pada kelas turunannya.

## Keterangan Hubungan

- Inheritance: hubungan pewarisan kelas.
- Aggregation: HariPerjalanan menampung beberapa ItemAgenda.
- Composition: RencanaPerjalanan memiliki beberapa HariPerjalanan.
- Association: RencanaPerjalanan menggunakan AnggaranPerjalanan.

## Hubungan IS-A dan HAS-A
1. IS-A (Inheritance)
- Transportasi IS-A ItemAgenda.
- AkomodasiKegiatan IS-A ItemAgenda.
- AnggaranKetat IS-A AnggaranPerjalanan.
- AnggaranFleksibel IS-A AnggaranPerjalanan.
2. HAS-A
- HariPerjalanan HAS-A ItemAgenda (Aggregation).
- RencanaPerjalanan HAS-A HariPerjalanan (Composition).
- RencanaPerjalanan HAS-A AnggaranPerjalanan (Association).