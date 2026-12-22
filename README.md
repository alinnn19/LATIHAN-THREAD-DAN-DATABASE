# Daftar Pasien: Thread dan Database pada Java

Aplikasi GUI (Java Swing) untuk mengelola data pasien dengan CRUD ke database MySQL.

## Struktur
| File | Isi |
|---|---|
| `src/DaftarPasienDB.java` | GUI, thread, dan `main` |
| `src/DataPasien.java` | DAO: CRUD, PreparedStatement, transaction, ResultSet |
| `src/Koneksi.java` | Koneksi database |
| `src/Pasien.java` | Model data pasien |
| `sql/database.sql` | Pembuatan database dan tabel |
| `lib/` | Tempat file JAR connector |

## Cara menjalankan
1. Nyalakan MySQL (misalnya lewat XAMPP).
2. Jalankan isi `sql/database.sql` di phpMyAdmin atau MySQL client.
3. Download MySQL Connector/J (.jar) dan taruh di folder `lib/`.
4. Di VS Code: JAVA PROJECTS > Referenced Libraries > tambahkan JAR tersebut.
5. Sesuaikan user dan password di `src/Koneksi.java`.
6. Run `DaftarPasienDB.java`.

## Konsep yang dipakai
- **DAO**: class `DataPasien` adalah DAO-nya; seluruh SQL berada di sana, terpisah dari GUI.
- **PreparedStatement**: input pengguna dikirim sebagai parameter, aman dari SQL injection.
- **Transaction**: perubahan data pasien dan pencatatan `log_aktivitas` di-`commit` bersama; jika salah satu gagal, di-`rollback`.
- **ResultSet**: membaca hasil SELECT dan ID yang baru dibuat.
- **Thread dan invokeLater**: database diakses di thread terpisah, lalu GUI diperbarui lewat `SwingUtilities.invokeLater`.

Alur klik: tombol diklik > tombol dinonaktifkan > label "Saving..." > thread database > `invokeLater` > tabel diperbarui > tombol aktif kembali.

Jeda `Thread.sleep(800)` sengaja ditambahkan agar status proses terlihat.

## Screenshot
### Proses menyimpan


### Tambah data (Create dan Read)
![Tambah]
### Ubah data (Update)
![Ubah]

### Hapus data (Delete)
![Konfirmasi]
![Setelah hapus]
