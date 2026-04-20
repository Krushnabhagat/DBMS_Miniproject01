package jobtracker;

import java.sql.*;
import java.util.*;

public class ApplicationDAO {

    // ── CREATE ────────────────────────────────────────────────────────────────
    public boolean addApplication(String company, String role, String type,
                                   String location, String applyDate, String deadline,
                                   String status, String source, String notes) {
        String sql = "INSERT INTO applications(company, role, type, location, apply_date, " +
                     "deadline, status, source, notes) VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, company);   ps.setString(2, role);
            ps.setString(3, type);      ps.setString(4, location);
            ps.setString(5, applyDate); ps.setString(6, deadline);
            ps.setString(7, status);    ps.setString(8, source);
            ps.setString(9, notes);
            ps.executeUpdate();
            return true;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    // ── READ ALL ──────────────────────────────────────────────────────────────
    public List<Object[]> getAllApplications() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT * FROM applications ORDER BY app_id DESC";
        try (Connection con = DBConnection.getConnection();
             ResultSet rs = con.createStatement().executeQuery(sql)) {
            while (rs.next())
                list.add(row(rs));
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // ── SEARCH ────────────────────────────────────────────────────────────────
    public List<Object[]> searchApplications(String keyword) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT * FROM applications WHERE company LIKE ? OR role LIKE ? " +
                     "OR status LIKE ? OR type LIKE ? OR location LIKE ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String k = "%" + keyword + "%";
            for (int i = 1; i <= 5; i++) ps.setString(i, k);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(row(rs));
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // ── FILTER BY STATUS ──────────────────────────────────────────────────────
    public List<Object[]> filterByStatus(String status) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT * FROM applications WHERE status=? ORDER BY app_id DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(row(rs));
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────
    public boolean updateApplication(int id, String company, String role, String type,
                                      String location, String applyDate, String deadline,
                                      String status, String source, String notes) {
        String sql = "UPDATE applications SET company=?, role=?, type=?, location=?, " +
                     "apply_date=?, deadline=?, status=?, source=?, notes=? WHERE app_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, company);   ps.setString(2, role);
            ps.setString(3, type);      ps.setString(4, location);
            ps.setString(5, applyDate); ps.setString(6, deadline);
            ps.setString(7, status);    ps.setString(8, source);
            ps.setString(9, notes);     ps.setInt(10, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    // ── DELETE ────────────────────────────────────────────────────────────────
    public boolean deleteApplication(int id) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "DELETE FROM applications WHERE app_id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    // ── STATS (for dashboard) ─────────────────────────────────────────────────
    public Map<String, Integer> getStatusCounts() {
        Map<String, Integer> map = new LinkedHashMap<>();
        String sql = "SELECT status, COUNT(*) AS cnt FROM applications GROUP BY status";
        try (Connection con = DBConnection.getConnection();
             ResultSet rs = con.createStatement().executeQuery(sql)) {
            while (rs.next()) map.put(rs.getString("status"), rs.getInt("cnt"));
        } catch (Exception e) { e.printStackTrace(); }
        return map;
    }

    public int getTotalCount() {
        try (Connection con = DBConnection.getConnection();
             ResultSet rs = con.createStatement().executeQuery(
                     "SELECT COUNT(*) FROM applications")) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    // ── HELPER ───────────────────────────────────────────────────────────────
    private Object[] row(ResultSet rs) throws SQLException {
        return new Object[]{
            rs.getInt("app_id"),         rs.getString("company"),
            rs.getString("role"),        rs.getString("type"),
            rs.getString("location"),    rs.getString("apply_date"),
            rs.getString("deadline"),    rs.getString("status"),
            rs.getString("source"),      rs.getString("notes")
        };
    }
}
