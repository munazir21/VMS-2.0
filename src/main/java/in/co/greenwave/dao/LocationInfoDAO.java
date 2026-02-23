package in.co.greenwave.dao;


import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;

import in.co.greenwave.model.LocationInfoModel;




public class LocationInfoDAO     {
	
	ConnectDB conn=null;
	PreparedStatement prst=null;
	ResultSet rs=null;

	    public void insertData(LocationInfoModel loc) {
	        try (Connection con = ConnectDB.getConnection()) {
	            String sql = "INSERT INTO LocationInfo(locationCode,locationname,ipAddress,readerNo,antenaNo,locationType) VALUES (?,?,?,?,?,?)";
	            PreparedStatement ps = con.prepareStatement(sql);
	            ps.setString(1, loc.getLocationCode());
	            ps.setString(2, loc.getLocation());
	            ps.setString(3, loc.getIpAddress());
	            ps.setString(4, loc.getReaderNo());
	            ps.setInt(5, loc.getantenaNo());
	            ps.setString(6, loc.getLocationType());
	            ps.executeUpdate();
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
	                loc.setantenaNo(rs.getInt("antenaNo"));
	                loc.setLocationType(rs.getString("locationType"));
	                list.add(loc);
	            }
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	        return list;
	    }
	 
	    
	    public void deleteLocation(String locationCode) {
	    	System.out.println("Deleting:  locationcode " + locationCode);
	        String sql = "DELETE FROM LocationInfo WHERE locationCode = ?";
	        try (Connection con = ConnectDB.getConnection();
	             PreparedStatement ps = con.prepareStatement(sql)) {

	            ps.setString(1, locationCode);
	            ps.executeUpdate();

	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    
	}
	    
	    public void updateLocation(LocationInfoModel loc) {
	        String sql = "UPDATE LocationInfo SET locationname = ?, ipAddress = ?, readerNo = ?, antenaNo = ?, locationType = ? WHERE locationCode = ?";
	        
	        try (Connection con = ConnectDB.getConnection();
	             PreparedStatement ps = con.prepareStatement(sql)) {
	            
	            ps.setString(1, loc.getLocation());
	            ps.setString(2, loc.getIpAddress());
	            ps.setString(3, loc.getReaderNo());
	            ps.setInt(4, loc.getantenaNo());
	            ps.setString(5, loc.getLocationType());
	            ps.setString(6, loc.getLocationCode());
	            
	            ps.executeUpdate();
	            
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }
	    
	    }

  

	
	

