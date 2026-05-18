package in.co.greenwave.dao;


import java.io.Serializable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import in.co.greenwave.model.User;


public class UserDao implements Serializable {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	
	  public boolean validateUser(String userId, String encodedPassword) {
	  
	  String sql =
	  "SELECT USER_ID FROM VMS_USERS WHERE USER_ID = ? AND PASSWORD = ? AND ACTIVE = 1"
	  ;
	  
	  try (Connection con = ConnectDB.getConnection(); PreparedStatement ps =
	  con.prepareStatement(sql)) {
	  
	  ps.setString(1, userId); ps.setString(2, encodedPassword);
	  
	  ResultSet rs = ps.executeQuery();
	  
	  if (rs.next()) { return true; // user found
	  }
	  }
	  
	  
	  catch (Exception e) { e.printStackTrace();
	  }
	  
	  return false; }
	  
	  
	   public void insertUser(String userId, String passwordHash, String role) {
			  
			  String sql =
			  "INSERT INTO VMS_USERS (USER_ID, PASSWORD, ACTIVE, ROLE) VALUES (?, ?, 1, ?)"
			  ;
			  
			  try (Connection con = ConnectDB.getConnection(); PreparedStatement ps =
			  con.prepareStatement(sql)) {
			  
			  ps.setString(1, userId); ps.setString(2, passwordHash); ps.setString(3,
			  role);
			  
			  ps.executeUpdate();
			 
			  } catch (Exception e) { e.printStackTrace(); } }
	

	   public List<String> getUserPermissions(String userId) {

		    List<String> pages = new ArrayList<>();

		    String sql = "SELECT PAGE_NAME FROM USER_PERMISSION WHERE USER_ID = ?";

		    try (Connection con = ConnectDB.getConnection();
		         PreparedStatement ps = con.prepareStatement(sql)) {

		        ps.setString(1, userId);

		        ResultSet rs = ps.executeQuery();

		        while (rs.next()) {
		            pages.add(rs.getString("PAGE_NAME"));
		        }

		    } catch (Exception e) {
		        e.printStackTrace();
		    }

		    return pages;
		}

		public void deletePermissions(String userId) {

		    String sql = "DELETE FROM USER_PERMISSION WHERE USER_ID = ?";

		    try (Connection con = ConnectDB.getConnection();
		         PreparedStatement ps = con.prepareStatement(sql)) {
		        ps.setString(1, userId);
		        ps.executeUpdate();
		    } catch (Exception e) {
		        e.printStackTrace();
		    }
		}

		
		public void insertPermission(String userId, String pageName) {

		    String sql = "INSERT INTO USER_PERMISSION (USER_ID, PAGE_NAME) VALUES (?, ?)";

		    try (Connection con = ConnectDB.getConnection();
		         PreparedStatement ps = con.prepareStatement(sql)) {

		        ps.setString(1, userId);
		        ps.setString(2, pageName);
		        ps.executeUpdate();

		    } catch (Exception e) {
		        e.printStackTrace();
		    }
		}

		public List<String> getAllPageNames() {

		    List<String> pages = new ArrayList<>();

		    pages.add("LocationMaster");
		    pages.add("PathMaster");
		    pages.add("TagRegister");
		    pages.add("CameraConfig");
		    pages.add("CardAllocation");
		    pages.add("ReaderDetails");
		    pages.add("DashBoard");
		    pages.add("UserManagement");
		    pages.add("AdminDashboard");

		    return pages;
		}
	  
	  
	/*
	 * public void insertUser(String userId, String passwordHash, String fullName) {
	 * 
	 * String sql =
	 * "INSERT INTO APP_USER (USER_ID, PASSWORD_HASH, FULL_NAME, ACTIVE) VALUES (?, ?, ?, 1)"
	 * ;
	 * 
	 * try(Connection con = ConnectDB.getConnection(); PreparedStatement ps =
	 * con.prepareStatement(sql)) {
	 * 
	 * ps.setString(1, userId); ps.setString(2, passwordHash); ps.setString(3,
	 * fullName);
	 * 
	 * ps.executeUpdate();
	 * 
	 * } catch(Exception e){ e.printStackTrace(); } }
	 * 
	 * 
	 * 
	 * 
	 
	 * 
	 * public void updatePassword(String userId, String newPasswordHash) {
	 * 
	 * String sql = "UPDATE APP_USER SET PASSWORD_HASH=? WHERE USER_ID=?";
	 * 
	 * try(Connection con = ConnectDB.getConnection(); PreparedStatement ps =
	 * con.prepareStatement(sql)) {
	 * 
	 * ps.setString(1, newPasswordHash); ps.setString(2, userId);
	 * 
	 * ps.executeUpdate();
	 * 
	 * } catch(Exception e){ e.printStackTrace(); } }
	 * 
	 * public boolean validateUser(String userId, String encodedPassword) {
	 * 
	 * String sql =
	 * "SELECT USER_ID FROM VMS_USERS WHERE USER_ID = ? AND PASSWORD = ? AND ACTIVE = 1"
	 * ;
	 * 
	 * try (Connection con = ConnectDB.getConnection(); PreparedStatement ps =
	 * con.prepareStatement(sql)) {
	 * 
	 * ps.setString(1, userId); ps.setString(2, encodedPassword);
	 * 
	 * ResultSet rs = ps.executeQuery();
	 * 
	 * if (rs.next()) { return true; }
	 * 
	 * } catch (Exception e) { e.printStackTrace(); }
	 * 
	 * return false; }
	 * 
	 * 
	 * public String getUserRole(String userId) {
	 * 
	 * String sql = "SELECT ROLE FROM VMS_USERS WHERE USER_ID = ? AND ACTIVE = 1";
	 * 
	 * try (Connection con = ConnectDB.getConnection(); PreparedStatement ps =
	 * con.prepareStatement(sql)) {
	 * 
	 * ps.setString(1, userId);
	 * 
	 * ResultSet rs = ps.executeQuery();
	 * 
	 * if (rs.next()) { return rs.getString("ROLE"); }
	 * 
	 * } catch (Exception e) { e.printStackTrace(); }
	 * 
	 * return null; }
	 * 
	 * public void insertUser(String userId, String passwordHash, String role) {
	 * 
	 * String sql =
	 * "INSERT INTO VMS_USERS (USER_ID, PASSWORD, ACTIVE, ROLE) VALUES (?, ?, 1, ?)"
	 * ;
	 * 
	 * try (Connection con = ConnectDB.getConnection(); PreparedStatement ps =
	 * con.prepareStatement(sql)) {
	 * 
	 * ps.setString(1, userId); ps.setString(2, passwordHash); ps.setString(3,
	 * role);
	 * 
	 * ps.executeUpdate();
	 * 
	 * } catch (Exception e) { e.printStackTrace(); } }
	 * 
	 * public void updatePassword(String userId, String newPasswordHash) {
	 * 
	 * String sql = "UPDATE VMS_USERS SET PASSWORD = ? WHERE USER_ID = ?";
	 * 
	 * try (Connection con = ConnectDB.getConnection(); PreparedStatement ps =
	 * con.prepareStatement(sql)) {
	 * 
	 * ps.setString(1, newPasswordHash); ps.setString(2, userId);
	 * 
	 * ps.executeUpdate();
	 * 
	 * } catch (Exception e) { e.printStackTrace(); } }
	 */

    public void updateUserRoleAndStatus(String userId, String role, boolean active) {
    	
    	System.out.println("updateUserRole method is calling"+userId);
    	System.out.println("updateUserRole method is calling"+role);
    	System.out.println("updateUserRole method is calling"+active);
    	
    	System.out.println("updateUserRole method is calling");

        String sql = "UPDATE VMS_USERS SET ROLE = ?, ACTIVE = ? WHERE USER_ID = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, role);
            ps.setBoolean(2, active);
            ps.setString(3, userId);

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void deleteUser(String userId) {

        String sql = "DELETE FROM VMS_USERS WHERE USER_ID = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, userId);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<User> getAllUsers() {

        List<User> users = new ArrayList<>();

        String sql = "SELECT USER_ID, PASSWORD, ACTIVE, ROLE FROM VMS_USERS WHERE ROLE != 'ADMIN' ORDER BY USER_ID  ";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                User user = new User();
                user.setUserId(rs.getString("USER_ID"));
                user.setPassword(rs.getString("PASSWORD"));
                user.setActive(rs.getBoolean("ACTIVE"));
                user.setRole(rs.getString("ROLE"));
                users.add(user);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return users;
    }

    public boolean userExists(String userId) {

        String sql = "SELECT USER_ID FROM VMS_USERS WHERE USER_ID = ?";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, userId);

            ResultSet rs = ps.executeQuery();

            return rs.next();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }
    
    public String getUserRole(String userId) {

        String sql = "SELECT ROLE FROM VMS_USERS WHERE USER_ID = ? AND ACTIVE = 1";

        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, userId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getString("ROLE");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }


	public void updatePassword(String loggedUser, String encodedNew) {
		// TODO Auto-generated method stub
		
	}
}