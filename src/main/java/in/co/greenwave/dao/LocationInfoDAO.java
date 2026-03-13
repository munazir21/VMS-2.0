package in.co.greenwave.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;

import in.co.greenwave.model.LocationInfoModel;

public class LocationInfoDAO {

	ConnectDB conn = null;
	PreparedStatement prst = null;
	ResultSet rs = null;

	/*
	 * public void insertData(LocationInfoModel loc) { try (Connection con =
	 * ConnectDB.getConnection()) { String sql =
	 * "INSERT INTO LocationInfo(locationCode,locationname,ipAddress,readerNo,antenaNo,locationType) VALUES (?,?,?,?,?,?)"
	 * ; PreparedStatement ps = con.prepareStatement(sql); ps.setString(1,
	 * loc.getLocationCode()); ps.setString(2, loc.getLocation()); ps.setString(3,
	 * loc.getIpAddress()); ps.setString(4, loc.getReaderNo()); ps.setInt(5,
	 * loc.getantenaNo()); ps.setString(6, loc.getLocationType());
	 * ps.executeUpdate(); } catch (Exception e) { e.printStackTrace(); } }
	 */
	
	public void insertData(LocationInfoModel loc) {

	    String insertSql = "INSERT INTO LocationInfo(locationCode,locationname,ipAddress,readerNo,antenaNo,locationType) "
	            + "VALUES (?,?,?,?,?,?)";

	    try (Connection con = ConnectDB.getConnection()) {

	        PreparedStatement ps = con.prepareStatement(insertSql);

	        ps.setString(1, loc.getLocationCode());
	        ps.setString(2, loc.getLocation());
	        ps.setString(3, loc.getIpAddress());
	        ps.setString(4, loc.getReaderNo());
	        ps.setString(5, loc.getantenaNo());
	        ps.setString(6, loc.getLocationType());

	        ps.executeUpdate();

	        System.out.println("Location inserted successfully!");

	        // 🔎 Create New Data String
	        String newData = "LocationCode=" + loc.getLocationCode()
	                + ", Name=" + loc.getLocation()
	                + ", IP=" + loc.getIpAddress()
	                + ", Reader=" + loc.getReaderNo()
	                + ", Antena=" + loc.getantenaNo()
	                + ", Type=" + loc.getLocationType();

	        // 👤 Get Logged User
	        String user = (String) FacesContext.getCurrentInstance()
	                .getExternalContext()
	                .getSessionMap()
	                .get("LOGGED_USER");

	        // 📊 Insert Audit Log
	        String auditSql = "INSERT INTO VMS_AUDIT_LOG "
	                + "(MODULE_NAME, ACTION_TYPE, RECORD_ID, ACTION_BY, ACTION_TIME, OLD_DATA, NEW_DATA) "
	                + "VALUES (?, ?, ?, ?, GETDATE(), ?, ?)";

	        PreparedStatement auditPs = con.prepareStatement(auditSql);

	        auditPs.setString(1, "Location");
	        auditPs.setString(2, "INSERT");
	        auditPs.setString(3, loc.getLocationCode());
	        auditPs.setString(4, user);
	        auditPs.setString(5, null);
	        auditPs.setString(6, newData);

	        auditPs.executeUpdate();

	        System.out.println("Audit log saved for location insert!");

	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	}

	public List<LocationInfoModel> findAllLocation() {
		List<LocationInfoModel> list = new ArrayList<LocationInfoModel>();
		try (Connection con = ConnectDB.getConnection()) {
			String sql = "SELECT * FROM LocationInfo";
			ResultSet rs = con.prepareStatement(sql).executeQuery();

			while (rs.next()) {
				LocationInfoModel loc = new LocationInfoModel();
				loc.setLocationCode(rs.getString("locationCode"));
				loc.setLocation(rs.getString("locationname"));
				loc.setIpAddress(rs.getString("ipAddress"));
				loc.setReaderNo(rs.getString("readerNo"));
				loc.setantenaNo(rs.getString("antenaNo"));
				loc.setLocationType(rs.getString("locationType"));
				list.add(loc);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return list;
	}

	/*
	 * public void deleteLocation(String locationCode) {
	 * System.out.println("Deleting:  locationcode " + locationCode); String sql =
	 * "DELETE FROM LocationInfo WHERE locationCode = ?"; try (Connection con =
	 * ConnectDB.getConnection(); PreparedStatement ps = con.prepareStatement(sql))
	 * {
	 * 
	 * ps.setString(1, locationCode); ps.executeUpdate();
	 * 
	 * } catch (Exception e) { e.printStackTrace(); }
	 * 
	 * }
	 */
	
	public void deleteLocation(String locationCode) {

	    System.out.println("Deleting: locationcode " + locationCode);

	    String selectSql = "SELECT locationCode, locationname, ipAddress, readerNo, antenaNo, locationType "
	                     + "FROM LocationInfo WHERE locationCode = ?";

	    String deleteSql = "DELETE FROM LocationInfo WHERE locationCode = ?";

	    try (Connection con = ConnectDB.getConnection()) {

	        // 🔎 1. GET OLD DATA BEFORE DELETE
	        PreparedStatement selectPs = con.prepareStatement(selectSql);
	        selectPs.setString(1, locationCode);

	        ResultSet rs = selectPs.executeQuery();

	        String oldData = "";

	        if (rs.next()) {
	            oldData = "LocationCode=" + rs.getString("locationCode").trim()
	                    + ", Name=" + rs.getString("locationname").trim()
	                    + ", IP=" + rs.getString("ipAddress").trim()
	                    + ", Reader=" + rs.getString("readerNo").trim()
	                    + ", Antena=" + rs.getInt("antenaNo")
	                    + ", Type=" + rs.getString("locationType").trim();
	        }

	        // 🗑 2. DELETE LOCATION
	        PreparedStatement ps = con.prepareStatement(deleteSql);
	        ps.setString(1, locationCode);

	        int rows = ps.executeUpdate();

	        if (rows > 0) {

	            System.out.println("Location deleted successfully!");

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

	            auditPs.setString(1, "Location");
	            auditPs.setString(2, "DELETE");
	            auditPs.setString(3, locationCode);
	            auditPs.setString(4, user);
	            auditPs.setString(5, oldData);
	            auditPs.setString(6, null);

	            auditPs.executeUpdate();

	            System.out.println("Audit log inserted for location delete!");

	        } else {
	            System.out.println("No location found to delete.");
	        }

	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	}
	
	
	/*
	 * public void updateLocation(LocationInfoModel loc) {
	 * 
	 * String sql = "UPDATE LocationInfo " +
	 * "SET locationCode = ?,locationname = ?, ipAddress = ?, readerNo = ?, antenaNo = ?, locationType = ? "
	 * + "WHERE locationCode = ? OR ipAddress = ? OR locationname = ?";
	 * 
	 * try (Connection con = ConnectDB.getConnection(); PreparedStatement ps =
	 * con.prepareStatement(sql)) {
	 * 
	 * // SET values (new values you want to save) ps.setString(1,
	 * loc.getLocationCode()); ps.setString(2, loc.getLocation()); ps.setString(3,
	 * loc.getIpAddress()); ps.setString(4, loc.getReaderNo()); ps.setInt(5,
	 * loc.getAntenaNo()); ps.setString(6, loc.getLocationType());
	 * 
	 * // WHERE match values (any one match will update) ps.setString(7,
	 * loc.getLocationCode()); ps.setString(8, loc.getIpAddress()); ps.setString(9,
	 * loc.getLocation());
	 * 
	 * int rows = ps.executeUpdate(); System.out.println("Rows updated: " + rows);
	 * 
	 * } catch (Exception e) { e.printStackTrace(); } }
	 */
	
	public void updateLocation(LocationInfoModel loc) {

	    String selectSql = "SELECT locationCode, locationname, ipAddress, readerNo, antenaNo, locationType "
	                     + "FROM LocationInfo WHERE locationCode = ? OR ipAddress = ? OR locationname = ?";

	    String updateSql = "UPDATE LocationInfo "
	            + "SET locationCode = ?, locationname = ?, ipAddress = ?, readerNo = ?, antenaNo = ?, locationType = ? "
	            + "WHERE locationCode = ? OR ipAddress = ? OR locationname = ?";

	    try (Connection con = ConnectDB.getConnection()) {

	        // 🔎 1. GET OLD DATA
	        PreparedStatement selectPs = con.prepareStatement(selectSql);
	        selectPs.setString(1, loc.getLocationCode());
	        selectPs.setString(2, loc.getIpAddress());
	        selectPs.setString(3, loc.getLocation());

	        ResultSet rs = selectPs.executeQuery();

	        String oldData = "";

	        if (rs.next()) {
	            oldData = "LocationCode=" + rs.getString("locationCode").trim()
	                    + ", Name=" + rs.getString("locationname").trim()
	                    + ", IP=" + rs.getString("ipAddress").trim()
	                    + ", Reader=" + rs.getString("readerNo").trim()
	                    + ", Antena=" + rs.getInt("antenaNo")
	                    + ", Type=" + rs.getString("locationType").trim();
	        }

	        // ✏ 2. UPDATE LOCATION
	        PreparedStatement ps = con.prepareStatement(updateSql);

	        ps.setString(1, loc.getLocationCode());
	        ps.setString(2, loc.getLocation());
	        ps.setString(3, loc.getIpAddress());
	        ps.setString(4, loc.getReaderNo());
	        ps.setString(5, loc.getAntenaNo());
	        ps.setString(6, loc.getLocationType());

	        ps.setString(7, loc.getLocationCode());
	        ps.setString(8, loc.getIpAddress());
	        ps.setString(9, loc.getLocation());

	        int rows = ps.executeUpdate();

	        if (rows > 0) {

	            System.out.println("Location updated successfully!");

	            // 🧾 CREATE NEW DATA STRING
	            String newData = "LocationCode=" + loc.getLocationCode().trim()
	                    + ", Name=" + loc.getLocation().trim()
	                    + ", IP=" + loc.getIpAddress().trim()
	                    + ", Reader=" + loc.getReaderNo().trim()
	                    + ", Antena=" + loc.getAntenaNo().trim()
	                    + ", Type=" + loc.getLocationType().trim();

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

	            auditPs.setString(1, "Location");
	            auditPs.setString(2, "UPDATE");
	            auditPs.setString(3, loc.getLocationCode());
	            auditPs.setString(4, user);
	            auditPs.setString(5, oldData);
	            auditPs.setString(6, newData);

	            auditPs.executeUpdate();

	            System.out.println("Audit log inserted for update!");

	        } else {
	            System.out.println("No location found to update.");
	        }

	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	}
}
