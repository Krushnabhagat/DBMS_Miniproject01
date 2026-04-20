package jobtracker;

import java.sql.*;

public class DashboardDAO {

    public int getApplicationCount(String status) {
        try (Connection con = DBConnection.getConnection()) {

            String sql = "SELECT COUNT(*) FROM applications WHERE status=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, status);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }
}