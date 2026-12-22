# Latihan Thread dan Database

Aplikasi Java Swing untuk mengelola data pasien (CRUD) dengan database MySQL.

## Cara menjalankan
1. Nyalakan MySQL, lalu jalankan SQL di bawah.
2. Tambahkan MySQL Connector (.jar) ke Referenced Libraries.
3. Jalankan `DaftarPasienRS.java`.

```sql
CREATE DATABASE IF NOT EXISTS YoshiHealthCenter;
USE YoshiHealthCenter;

CREATE TABLE IF NOT EXISTS pasien (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    nama    VARCHAR(100) NOT NULL,
    umur    INT NOT NULL,
    keluhan VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS log_aktivitas (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    aksi      VARCHAR(20) NOT NULL,
    pasien_id INT NOT NULL,
    waktu     TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

## Konsep yang dipakai
- **DAO**: `DataPasien` menangani CRUD, terpisah dari GUI.
- **PreparedStatement** dan **ResultSet**: menjalankan query dan membaca hasilnya.
- **Transaction**: data dan log disimpan bersama (`commit`), dibatalkan jika gagal (`rollback`).
- **Thread dan invokeLater**: database jalan di thread lain, lalu GUI diperbarui.
- Saat menyimpan, tombol dinonaktifkan dan muncul label "Saving...".

## Screenshot

### Tambah data
![Tambah](Screenshot/TambahPasien.png)
![Tambah](Screenshot/HasilTambahPasien.png)

### Ubah data
![Ubah](Screenshot/UbahUmur.png)
![Ubah](Screenshot/HasilUbahUmur.png)

### Hapus data
![Hapus](Screenshot/HapusPasien.png)
![Hapus](Screenshot/HasilHapusPasien.png)
