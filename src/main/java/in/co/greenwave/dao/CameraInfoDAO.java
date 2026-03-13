package in.co.greenwave.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import javax.faces.context.FacesContext;

import in.co.greenwave.model.CameraInfoModel;

public class CameraInfoDAO {

	ConnectDB conn = null;
	PreparedStatement prst = null;
	ResultSet rs = null;

	public List<CameraInfoModel> getCameraInfo() {

		String sql = "SELECT * FROM CameraInfo";
		List<CameraInfoModel> cameraInfo = new ArrayList<CameraInfoModel>();
		try (Connection connection = ConnectDB.getConnection();) {
			PreparedStatement statement = connection.prepareStatement(sql);
			ResultSet rs = statement.executeQuery();
			while (rs.next()) {
				CameraInfoModel camera = new CameraInfoModel();
				camera.setCamCode(rs.getString("camCode"));
				camera.setActive(rs.getBoolean("active"));
				camera.setIp(rs.getString("ip"));
				camera.setLocationCode(rs.getString("locationCode"));
				camera.setDescription(rs.getString("Description"));
				camera.setUserId(rs.getString("userId"));
				camera.setPassword(rs.getString("Password"));
				cameraInfo.add(camera);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return cameraInfo;
	}

	public void saveCameraInfo(CameraInfoModel cameraInfo) {
		System.out.println(
				"cameraInfocameraInfocameraInfocameraInfocameraInfocameraInfocameraInfocameraInfo" + cameraInfo);
		String sql = "INSERT INTO CameraInfo " + " (CamCode, Active, IP, LocationCode, Description, userid, password)"
				+ " VALUES (?, ?, ?, ?, ?, ?, ?)";

		try (Connection con = ConnectDB.getConnection(); PreparedStatement prst = con.prepareStatement(sql)) {

			prst.setString(1, cameraInfo.getCamCode());
			prst.setBoolean(2, cameraInfo.isActive());
			prst.setString(3, cameraInfo.getIp());
			prst.setString(4, cameraInfo.getLocationCode());
			prst.setString(5, cameraInfo.getDescription());
			prst.setString(6, cameraInfo.getUserId());
			prst.setString(7, cameraInfo.getPassword());
			prst.executeUpdate();
			System.out.println("Camera Info inserted successfully!");
			  // 🔎 AUDIT LOG INSERT
	        String auditSql = "INSERT INTO VMS_AUDIT_LOG "
	                + "(MODULE_NAME, ACTION_TYPE, RECORD_ID, ACTION_BY, ACTION_TIME, OLD_DATA, NEW_DATA) "
	                + "VALUES (?, ?, ?, ?, GETDATE(), ?, ?)";

	        PreparedStatement auditPs = con.prepareStatement(auditSql);

	        String loggedUser = (String) FacesContext.getCurrentInstance()
	                .getExternalContext()
	                .getSessionMap()
	                .get("LOGGED_USER");

	        auditPs.setString(1, "Camera");
	        auditPs.setString(2, "INSERT");
	        auditPs.setString(3, cameraInfo.getCamCode());
	        auditPs.setString(4, loggedUser);
	        auditPs.setString(5, null); // old data
	        auditPs.setString(6, cameraInfo.toString()); // new data

	        auditPs.executeUpdate();

	        System.out.println("Audit log saved!");

		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	
	
	public void updateCameraInfo(CameraInfoModel cameraInfo) {

	    String selectSql = "SELECT CamCode, Active, IP, LocationCode, Description, userid, password "
	                     + "FROM CameraInfo WHERE CamCode = ? OR IP = ?";

	    String updateSql = "UPDATE CameraInfo "
	            + "SET CamCode = ?, Active = ?, IP = ?, LocationCode = ?, Description = ?, userid = ?, password = ? "
	            + "WHERE CamCode = ? OR IP = ?";

	    try (Connection con = ConnectDB.getConnection()) {

	        // 🔎 1. GET OLD DATA
	        PreparedStatement selectPs = con.prepareStatement(selectSql);
	        selectPs.setString(1, cameraInfo.getCamCode());
	        selectPs.setString(2, cameraInfo.getIp());

	        ResultSet rs = selectPs.executeQuery();

	        String oldData = "";
	        if (rs.next()) {
	            oldData = "CamCode=" + rs.getString("CamCode").trim()
	                    + ", Active=" + rs.getBoolean("Active")
	                    + ", IP=" + rs.getString("IP").trim()
	                    + ", LocationCode=" + rs.getString("LocationCode").trim()
	                    + ", Description=" + rs.getString("Description").trim()
	                    + ", User=" + rs.getString("userid").trim();
	        }

	        // ✏ 2. UPDATE CAMERA
	        PreparedStatement prst = con.prepareStatement(updateSql);

	        prst.setString(1, cameraInfo.getCamCode());
	        prst.setBoolean(2, cameraInfo.isActive());
	        prst.setString(3, cameraInfo.getIp());
	        prst.setString(4, cameraInfo.getLocationCode());
	        prst.setString(5, cameraInfo.getDescription());
	        prst.setString(6, cameraInfo.getUserId());
	        prst.setString(7, cameraInfo.getPassword());

	        prst.setString(8, cameraInfo.getCamCode());
	        prst.setString(9, cameraInfo.getIp());

	        int rows = prst.executeUpdate();

	        if (rows > 0) {

	            System.out.println("Camera Info updated successfully!");

	            // 🧾 3. CREATE NEW DATA STRING
	            String newData = "CamCode=" + cameraInfo.getCamCode()
	                    + ", Active=" + cameraInfo.isActive()
	                    + ", IP=" + cameraInfo.getIp()
	                    + ", LocationCode=" + cameraInfo.getLocationCode()
	                    + ", Description=" + cameraInfo.getDescription()
	                    + ", User=" + cameraInfo.getUserId();

	            // 👤 GET LOGGED USER
	            String user = (String) FacesContext.getCurrentInstance()
	                    .getExternalContext()
	                    .getSessionMap()
	                    .get("LOGGED_USER");

	            // 📊 INSERT AUDIT LOG
	            String auditSql = "INSERT INTO VMS_AUDIT_LOG "
	                    + "(MODULE_NAME, ACTION_TYPE, RECORD_ID, ACTION_BY, ACTION_TIME, OLD_DATA, NEW_DATA) "
	                    + "VALUES (?, ?, ?, ?, GETDATE(), ?, ?)";

	            PreparedStatement auditPs = con.prepareStatement(auditSql);

	            auditPs.setString(1, "Camera");
	            auditPs.setString(2, "UPDATE");
	            auditPs.setString(3, cameraInfo.getCamCode());
	            auditPs.setString(4, user);
	            auditPs.setString(5, oldData);
	            auditPs.setString(6, newData);

	            auditPs.executeUpdate();

	            System.out.println("Audit log inserted!");

	        } else {
	            System.out.println("No record found to update.");
	        }

	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	}

	/*
	 * public void updateCameraInfo(CameraInfoModel cameraInfo) { String sql =
	 * "UPDATE CameraInfo " +
	 * "SET CamCode = ?, Active = ?, IP = ?, LocationCode = ?, Description = ?, userid = ?, password = ? "
	 * + "WHERE CamCode = ? OR IP = ?"; try (Connection con =
	 * ConnectDB.getConnection(); PreparedStatement prst =
	 * con.prepareStatement(sql)) {
	 * 
	 * //PreparedStatement prst = con.prepareStatement(sql);
	 * 
	 * prst.setString(1, cameraInfo.getCamCode()); prst.setBoolean(2,
	 * cameraInfo.isActive()); prst.setString(3, cameraInfo.getIp());
	 * prst.setString(4, cameraInfo.getLocationCode()); prst.setString(5,
	 * cameraInfo.getDescription()); prst.setString(6, cameraInfo.getUserId());
	 * prst.setString(7, cameraInfo.getPassword());
	 * 
	 * prst.setString(8, cameraInfo.getCamCode()); // WHERE CamCode
	 * prst.setString(9, cameraInfo.getIp()); // WHERE IP int rows =
	 * prst.executeUpdate();
	 * 
	 * if (rows > 0) { System.out.println("Camera Info updated successfully!"); }
	 * else { System.out.println("No record found to update."); }
	 * 
	 * } catch (Exception e) { e.printStackTrace(); } }
	 */
	/*
	 * public void deleteCameraInfo(String camCode) { String sql =
	 * "DELETE FROM CameraInfo WHERE CamCode = ?"; try (Connection con =
	 * ConnectDB.getConnection(); PreparedStatement prst =
	 * con.prepareStatement(sql)) { prst.setString(1, camCode); int rows =
	 * prst.executeUpdate(); if (rows > 0) {
	 * System.out.println("Camera Info deleted successfully!"); } else {
	 * System.out.println("No record found to delete."); } } catch (Exception e) {
	 * e.printStackTrace(); } }
	 */

	public void deleteCameraInfo(String camCode) {

	    String selectSql = "SELECT CamCode, Active, IP, LocationCode, Description, userid "
	                     + "FROM CameraInfo WHERE CamCode = ?";

	    String deleteSql = "DELETE FROM CameraInfo WHERE CamCode = ?";

	    try (Connection con = ConnectDB.getConnection()) {

	        // 🔎 1. GET OLD DATA BEFORE DELETE
	        PreparedStatement selectPs = con.prepareStatement(selectSql);
	        selectPs.setString(1, camCode);

	        ResultSet rs = selectPs.executeQuery();

	        String oldData = "";

	        if (rs.next()) {
	            oldData = "CamCode=" + rs.getString("CamCode")
	                    + ", Active=" + rs.getBoolean("Active")
	                    + ", IP=" + rs.getString("IP")
	                    + ", LocationCode=" + rs.getString("LocationCode")
	                    + ", Description=" + rs.getString("Description")
	                    + ", User=" + rs.getString("userid");
	        }

	        // 🗑 2. DELETE CAMERA
	        PreparedStatement prst = con.prepareStatement(deleteSql);
	        prst.setString(1, camCode);

	        int rows = prst.executeUpdate();

	        if (rows > 0) {

	            System.out.println("Camera Info deleted successfully!");

	            // 👤 GET LOGGED USER
	            String user = (String) FacesContext.getCurrentInstance()
	                    .getExternalContext()
	                    .getSessionMap()
	                    .get("LOGGED_USER");

	            // 📊 INSERT AUDIT LOG
	            String auditSql = "INSERT INTO VMS_AUDIT_LOG "
	                    + "(MODULE_NAME, ACTION_TYPE, RECORD_ID, ACTION_BY, ACTION_TIME, OLD_DATA, NEW_DATA) "
	                    + "VALUES (?, ?, ?, ?, GETDATE(), ?, ?)";

	            PreparedStatement auditPs = con.prepareStatement(auditSql);

	            auditPs.setString(1, "Camera");
	            auditPs.setString(2, "DELETE");
	            auditPs.setString(3, camCode);
	            auditPs.setString(4, user);
	            auditPs.setString(5, oldData);
	            auditPs.setString(6, null);

	            auditPs.executeUpdate();

	            System.out.println("Audit log inserted for delete!");

	        } else {
	            System.out.println("No record found to delete.");
	        }

	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	}
	
}
