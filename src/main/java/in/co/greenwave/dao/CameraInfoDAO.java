package in.co.greenwave.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import in.co.greenwave.model.CameraInfoModel;

public class CameraInfoDAO {

	
	
	ConnectDB conn=null;
	PreparedStatement prst=null;
	ResultSet rs=null;
	
	public List<CameraInfoModel>  getCameraInfo(){
		
		String sql ="SELECT * FROM CameraInfo";
		List<CameraInfoModel>  cameraInfo=new ArrayList<CameraInfoModel>();
		try(Connection connection = ConnectDB.getConnection();) {
			PreparedStatement statement = connection.prepareStatement(sql);
			ResultSet rs = statement.executeQuery();
			while(rs.next()){
				CameraInfoModel  camera=new CameraInfoModel();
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
	
	
	
	public void saveCameraInfo(CameraInfoModel cameraInfo){
		System.out.println("cameraInfocameraInfocameraInfocameraInfocameraInfocameraInfocameraInfocameraInfo"+cameraInfo);
		  String sql = "INSERT INTO CameraInfo " +
	                 " (CamCode, Active, IP, LocationCode, Description, userid, password)" +
	                 " VALUES (?, ?, ?, ?, ?, ?, ?)";

	    try (Connection con = ConnectDB.getConnection();
	         PreparedStatement prst = con.prepareStatement(sql)) {
	        
	        prst.setString(1, cameraInfo.getCamCode());
	        prst.setBoolean(2, cameraInfo.isActive());
	        prst.setString(3, cameraInfo.getIp());
	        prst.setString(4, cameraInfo.getLocationCode());
	        prst.setString(5, cameraInfo.getDescription());
	        prst.setString(6, cameraInfo.getUserId());
	        prst.setString(7, cameraInfo.getPassword());
	      
	        prst.executeUpdate();

	        System.out.println("Camera Info inserted successfully!");
		
		
	}
	    catch (Exception e) {
			e.printStackTrace();
		}
	
	}
	
	
	public void updateCameraInfo(CameraInfoModel cameraInfo) {

	    String sql = "UPDATE CameraInfo SET " +
	                 "Active = ?, IP = ?, LocationCode = ?, " +
	                 "Description = ?, userid = ?, password = ? " +
	                 "WHERE CamCode = ?";

	    try (Connection con = ConnectDB.getConnection();
	         PreparedStatement prst = con.prepareStatement(sql)) {

	        prst.setBoolean(1, cameraInfo.isActive());
	        prst.setString(2, cameraInfo.getIp());
	        prst.setString(3, cameraInfo.getLocationCode());
	        prst.setString(4, cameraInfo.getDescription());
	        prst.setString(5, cameraInfo.getUserId());
	        prst.setString(6, cameraInfo.getPassword());
	        prst.setString(7, cameraInfo.getCamCode()); // WHERE condition

	        int rows = prst.executeUpdate();

	        if (rows > 0) {
	            System.out.println("Camera Info updated successfully!");
	        } else {
	            System.out.println("No record found to update.");
	        }

	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	}
	public void deleteCameraInfo(String camCode) {

	    String sql = "DELETE FROM CameraInfo WHERE CamCode = ?";

	    try (Connection con = ConnectDB.getConnection();
	         PreparedStatement prst = con.prepareStatement(sql)) {

	        prst.setString(1, camCode);

	        int rows = prst.executeUpdate();

	        if (rows > 0) {
	            System.out.println("Camera Info deleted successfully!");
	        } else {
	            System.out.println("No record found to delete.");
	        }

	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	}

	
}
