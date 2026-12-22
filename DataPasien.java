import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DataPasien {

    // CREATE: simpan pasien + catat log dalam SATU transaksi
    public void tambah(String nama, int umur, String keluhan) throws SQLException {
        String sql = "INSERT INTO pasien (nama, umur, keluhan) VALUES (?, ?, ?)";
        try (Connection conn = Koneksi.buka()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, nama);
                ps.setInt(2, umur);
                ps.setString(3, keluhan);
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    rs.next();
                    catatLog(conn, "TAMBAH", rs.getInt(1));
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // READ
    public List<Pasien> ambilSemua() throws SQLException {
        List<Pasien> daftar = new ArrayList<>();
        String sql = "SELECT id, nama, umur, keluhan FROM pasien ORDER BY id";
        try (Connection conn = Koneksi.buka();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(new Pasien(rs.getInt("id"), rs.getString("nama"),
                        rs.getInt("umur"), rs.getString("keluhan")));
            }
        }
        return daftar;
    }

    // UPDATE
    public void ubah(Pasien p) throws SQLException {
        String sql = "UPDATE pasien SET nama = ?, umur = ?, keluhan = ? WHERE id = ?";
        try (Connection conn = Koneksi.buka()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, p.getNama());
                ps.setInt(2, p.getUmur());
                ps.setString(3, p.getKeluhan());
                ps.setInt(4, p.getId());
                if (ps.executeUpdate() == 0) {
                    throw new SQLException("Data pasien tidak ditemukan");
                }
                catatLog(conn, "UBAH", p.getId());
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // DELETE
    public void hapus(int id) throws SQLException {
        String sql = "DELETE FROM pasien WHERE id = ?";
        try (Connection conn = Koneksi.buka()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                if (ps.executeUpdate() == 0) {
                    throw new SQLException("Data pasien tidak ditemukan");
                }
                catatLog(conn, "HAPUS", id);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private void catatLog(Connection conn, String aksi, int pasienId) throws SQLException {
        String sql = "INSERT INTO log_aktivitas (aksi, pasien_id) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, aksi);
            ps.setInt(2, pasienId);
            ps.executeUpdate();
        }
    }
}
