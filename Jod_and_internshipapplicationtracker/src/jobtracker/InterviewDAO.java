package jobtracker;

import java.sql.*;
import java.util.*;

public class InterviewDAO {

    public boolean addInterview(int appId, String round, String interviewDate,
                                 String mode, String interviewer, String result, String notes) {
        String sql = "INSERT INTO interviews(app_id, round, interview_date, mode, " +
                     "interviewer, result, notes) VALUES (?,?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, appId);         ps.setString(2, round);
            ps.setString(3, interviewDate); ps.setString(4, mode);
            ps.setString(5, interviewer); ps.setString(6, result);
            ps.setString(7, notes);
            ps.executeUpdate();
            return true;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    public boolean updateInterview(int id, String round, String interviewDate,
                                    String mode, String interviewer, String result, String notes) {
        String sql = "UPDATE interviews SET round=?, interview_date=?, mode=?, " +
                     "interviewer=?, result=?, notes=? WHERE interview_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, round); ps.setString(2, interviewDate);
            ps.setString(3, mode);  ps.setString(4, interviewer);
            ps.setString(5, result); ps.setString(6, notes);
            ps.setInt(7, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    public boolean deleteInterview(int id) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "DELETE FROM interviews WHERE interview_id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    public List<Object[]> getAllInterviews() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT i.*, a.company, a.role FROM interviews i " +
                     "JOIN applications a ON i.app_id = a.app_id ORDER BY i.interview_id DESC";
        try (Connection con = DBConnection.getConnection();
             ResultSet rs = con.createStatement().executeQuery(sql)) {
            while (rs.next())
                list.add(new Object[]{
                    rs.getInt("interview_id"),
                    rs.getString("company") + " — " + rs.getString("role"),
                    rs.getString("round"),        rs.getString("interview_date"),
                    rs.getString("mode"),         rs.getString("interviewer"),
                    rs.getString("result"),       rs.getString("notes")
                });
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public List<Object[]> searchInterviews(String keyword) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT i.*, a.company, a.role FROM interviews i " +
                     "JOIN applications a ON i.app_id=a.app_id " +
                     "WHERE a.company LIKE ? OR a.role LIKE ? OR i.round LIKE ? OR i.result LIKE ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String k = "%" + keyword + "%";
            for (int j = 1; j <= 4; j++) ps.setString(j, k);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(new Object[]{
                    rs.getInt("interview_id"),
                    rs.getString("company") + " — " + rs.getString("role"),
                    rs.getString("round"),        rs.getString("interview_date"),
                    rs.getString("mode"),         rs.getString("interviewer"),
                    rs.getString("result"),       rs.getString("notes")
                });
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    /** Returns list of (app_id, label) for the dropdown in Add Interview */
    public List<int[]> getAppIdList() {
        List<int[]> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             ResultSet rs = con.createStatement().executeQuery(
                     "SELECT app_id, company, role FROM applications ORDER BY app_id DESC")) {
            while (rs.next())
                list.add(new int[]{ rs.getInt("app_id") });
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    /** Returns app_id options as display strings "id: Company – Role" */
    public String[] getAppOptions() {
        List<String> opts = new ArrayList<>();
        opts.add("Select Application");
        try (Connection con = DBConnection.getConnection();
             ResultSet rs = con.createStatement().executeQuery(
                     "SELECT app_id, company, role FROM applications ORDER BY app_id DESC")) {
            while (rs.next())
                opts.add(rs.getInt("app_id") + ":  " +
                         rs.getString("company") + "  —  " + rs.getString("role"));
        } catch (Exception e) { e.printStackTrace(); }
        return opts.toArray(new String[0]);
    }
}
