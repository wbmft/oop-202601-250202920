package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Minggu 11. Aturan sama dengan JdbcAsetDAO. Aset dimuat lewat AsetDAO yang diberikan,
 * peminjam dari tabel peminjam (join atau query terpisah, keputusan Anda).
 */
public class JdbcPeminjamanDAO implements PeminjamanDAO {

    private static final String SQL_SIMPAN =
            "INSERT INTO peminjaman (id, peminjam_id, aset_kode, mulai, selesai, status) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SQL_CARI =
            "SELECT p.id, p.aset_kode, p.mulai, p.selesai, p.status, pm.id AS peminjam_id, pm.nama AS peminjam_nama "
                    + "FROM peminjaman p JOIN peminjam pm ON pm.id = p.peminjam_id WHERE p.id = ?";
    private static final String SQL_PERBARUI_STATUS = "UPDATE peminjaman SET status = ? WHERE id = ?";

    private final Supplier<Connection> sumberKoneksi;
    private final AsetDAO asetDao;

    public JdbcPeminjamanDAO(Supplier<Connection> sumberKoneksi, AsetDAO asetDao) {
        this.sumberKoneksi = sumberKoneksi;
        this.asetDao = asetDao;
    }

    @Override
    public void simpan(Peminjaman peminjaman) {
        try (Connection c = sumberKoneksi.get(); PreparedStatement ps = c.prepareStatement(SQL_SIMPAN)) {
            ps.setString(1, peminjaman.getId());
            ps.setString(2, peminjaman.getPeminjam().id());
            ps.setString(3, peminjaman.getAset().getKode());
            ps.setTimestamp(4, Timestamp.valueOf(peminjaman.getMulai()));
            ps.setTimestamp(5, Timestamp.valueOf(peminjaman.getSelesai()));
            ps.setString(6, peminjaman.getStatus().name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan peminjaman " + peminjaman.getId(), e);
        }
    }

    @Override
    public Optional<Peminjaman> cariById(String id) {
        String asetKode;
        Peminjam peminjam;
        Timestamp mulai;
        Timestamp selesai;
        StatusPeminjaman status;

        try (Connection c = sumberKoneksi.get(); PreparedStatement ps = c.prepareStatement(SQL_CARI)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                asetKode = rs.getString("aset_kode");
                peminjam = new Peminjam(rs.getString("peminjam_id"), rs.getString("peminjam_nama"));
                mulai = rs.getTimestamp("mulai");
                selesai = rs.getTimestamp("selesai");
                status = StatusPeminjaman.valueOf(rs.getString("status"));
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari peminjaman " + id, e);
        }

        Aset aset = asetDao.cariByKode(asetKode).orElseThrow(
                () -> new DataAksesException("Aset " + asetKode + " untuk peminjaman " + id + " tidak ditemukan", null));
        Peminjaman hasil = new Peminjaman(id, peminjam, aset, mulai.toLocalDateTime(), selesai.toLocalDateTime());
        hasil.setStatusDariPenyimpanan(status);
        return Optional.of(hasil);
    }

    @Override
    public boolean perbaruiStatus(String id, StatusPeminjaman status) {
        try (Connection c = sumberKoneksi.get(); PreparedStatement ps = c.prepareStatement(SQL_PERBARUI_STATUS)) {
            ps.setString(1, status.name());
            ps.setString(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memperbarui status peminjaman " + id, e);
        }
    }
}