
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class DaftarPasienRS extends JFrame {
    private final DataPasien dao = new DataPasien();

    private final JTextField txtNama = new JTextField();
    private final JTextField txtUmur = new JTextField();
    private final JTextField txtKeluhan = new JTextField();

    private final JButton btnTambah = new JButton("Tambah");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnMuat = new JButton("Muat Ulang");
    private final JLabel lblStatus = new JLabel("Siap");

    private final DefaultTableModel model =
            new DefaultTableModel(new String[] {"ID", "Nama", "Umur", "Keluhan"}, 0) {
                @Override
                public boolean isCellEditable(int baris, int kolom) {
                    return false;
                }
            };
    private final JTable tabel = new JTable(model);

    // Pekerjaan database yang boleh melempar Exception
    private interface TugasDB {
        void kerjakan() throws Exception;
    }

    public DaftarPasienRS() {
        super("Daftar Pasien");

        JPanel form = new JPanel(new GridLayout(3, 2, 5, 5));
        form.add(new JLabel("Nama"));
        form.add(txtNama);
        form.add(new JLabel("Umur"));
        form.add(txtUmur);
        form.add(new JLabel("Keluhan"));
        form.add(txtKeluhan);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.add(btnTambah);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnMuat);

        JPanel atas = new JPanel(new BorderLayout(5, 5));
        atas.add(form, BorderLayout.CENTER);
        atas.add(tombol, BorderLayout.SOUTH);

        JPanel isi = new JPanel(new BorderLayout(8, 8));
        isi.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        isi.add(atas, BorderLayout.NORTH);
        isi.add(new JScrollPane(tabel), BorderLayout.CENTER);
        isi.add(lblStatus, BorderLayout.SOUTH);
        setContentPane(isi);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getSelectionModel().addListSelectionListener(e -> isiForm());

        btnTambah.addActionListener(e -> tambah());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnMuat.addActionListener(e -> jalankan("Memuat...", "Data dimuat", null));

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(640, 450);
        setLocationRelativeTo(null);

        jalankan("Memuat...", "Data dimuat", null);
    }

    // Pola: DB di thread terpisah -> invokeLater -> perbarui GUI
    private void jalankan(String pesanProses, String pesanSukses, TugasDB tugas) {
        aturTombol(false);
        lblStatus.setText(pesanProses);

        new Thread(() -> {
            boolean tersimpan = false;
            try {
                if (tugas != null) {
                    tugas.kerjakan();
                    tersimpan = true;
                    Thread.sleep(800); // jeda simulasi agar status terlihat
                }
                List<Pasien> daftar = dao.ambilSemua();
                SwingUtilities.invokeLater(() -> {
                    tampilkan(daftar);
                    if (tugas != null) {
                        kosongkanForm();
                    }
                    lblStatus.setText(pesanSukses);
                    aturTombol(true);
                });
            } catch (Exception ex) {
                boolean sudahTersimpan = tersimpan;
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText(sudahTersimpan ? "Tersimpan, tapi gagal memuat data" : "Gagal");
                    aturTombol(true);
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Error",
                            JOptionPane.ERROR_MESSAGE);
                });
            }
        }).start();
    }

    private void tambah() {
        Pasien p = bacaForm(0);
        if (p != null) {
            jalankan("Saving...", "Data tersimpan",
                    () -> dao.tambah(p.getNama(), p.getUmur(), p.getKeluhan()));
        }
    }

    private void ubah() {
        int id = idTerpilih();
        if (id < 0) return;
        Pasien p = bacaForm(id);
        if (p != null) {
            jalankan("Saving...", "Data diubah", () -> dao.ubah(p));
        }
    }

    private void hapus() {
        int id = idTerpilih();
        if (id < 0) return;
        int jawab = JOptionPane.showConfirmDialog(this, "Hapus pasien ID " + id + "?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (jawab == JOptionPane.YES_OPTION) {
            jalankan("Deleting...", "Data dihapus", () -> dao.hapus(id));
        }
    }

    // Validasi input, mengembalikan null kalau tidak valid
    private Pasien bacaForm(int id) {
        String nama = txtNama.getText().trim();
        String keluhan = txtKeluhan.getText().trim();
        int umur;
        try {
            umur = Integer.parseInt(txtUmur.getText().trim());
        } catch (NumberFormatException e) {
            umur = -1;
        }
        if (nama.isEmpty() || keluhan.isEmpty() || umur < 0 || umur > 150) {
            JOptionPane.showMessageDialog(this, "Isi nama, keluhan, dan umur (0-150) dengan benar.");
            return null;
        }
        return new Pasien(id, nama, umur, keluhan);
    }

    private int idTerpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih data di tabel dulu.");
            return -1;
        }
        return (int) model.getValueAt(baris, 0);
    }

    private void isiForm() {
        int baris = tabel.getSelectedRow();
        if (baris >= 0) {
            txtNama.setText(model.getValueAt(baris, 1).toString());
            txtUmur.setText(model.getValueAt(baris, 2).toString());
            txtKeluhan.setText(model.getValueAt(baris, 3).toString());
        }
    }

    private void tampilkan(List<Pasien> daftar) {
        model.setRowCount(0);
        for (Pasien p : daftar) {
            model.addRow(new Object[] {p.getId(), p.getNama(), p.getUmur(), p.getKeluhan()});
        }
    }

    private void kosongkanForm() {
        txtNama.setText("");
        txtUmur.setText("");
        txtKeluhan.setText("");
        tabel.clearSelection();
    }

    private void aturTombol(boolean aktif) {
        btnTambah.setEnabled(aktif);
        btnUbah.setEnabled(aktif);
        btnHapus.setEnabled(aktif);
        btnMuat.setEnabled(aktif);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DaftarPasienRS().setVisible(true));
    }
}
