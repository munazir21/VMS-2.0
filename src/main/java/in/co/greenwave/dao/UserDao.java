package in.co.greenwave.dao;


import java.io.Serializable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;


public class UserDao implements Serializable {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public boolean validateUser(String userId, String encodedPassword) {

        String sql = "SELECT USER_ID FROM VMS_USERS WHERE USER_ID = ? AND PASSWORD = ? AND ACTIVE = 1";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, userId);
            ps.setString(2, encodedPassword);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return true;   // user found
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }
    
    public void insertUser(String userId, String passwordHash, String fullName) {

        String sql = "INSERT INTO APP_USER (USER_ID, PASSWORD_HASH, FULL_NAME, ACTIVE) VALUES (?, ?, ?, 1)";

        try(Connection con = ConnectDB.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, userId);
            ps.setString(2, passwordHash);
            ps.setString(3, fullName);

            ps.executeUpdate();

        } catch(Exception e){
            e.printStackTrace();
        }
    }
    
    public void updatePassword(String userId, String newPasswordHash) {

        String sql = "UPDATE APP_USER SET PASSWORD_HASH=? WHERE USER_ID=?";

        try(Connection con = ConnectDB.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, newPasswordHash);
            ps.setString(2, userId);

            ps.executeUpdate();

        } catch(Exception e){
            e.printStackTrace();
        }
    }
}