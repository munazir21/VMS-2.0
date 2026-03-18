
package in.co.greenwave.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import in.co.greenwave.dao.ConnectDB;
import in.co.greenwave.model.CardStatusModel;
import in.co.greenwave.model.LocationVehicleDTO;
import in.co.greenwave.model.VehicleDataModel;

public class DashboardDao {

	public int getTotalCards() {

		int count = 0;

		try (Connection con = ConnectDB.getConnection();
				PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM TagBank")) {

			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				count = rs.getInt(1);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return count;
	}

	public int getEngagedCards() {

		int count = 0;

		try (Connection con = ConnectDB.getConnection();
				PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM TITO_Data WHERE Active = 1")) {

			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				count = rs.getInt(1);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return count;
	}

	public int getFreeCards() {

		int count = 0;

		try (Connection con = ConnectDB.getConnection();
				PreparedStatement ps = con.prepareStatement(

						"SELECT COUNT(*) FROM TagBank WHERE RFID_Tag NOT IN "
								+ "(SELECT RFID_Tag FROM TITO_Data WHERE Active=1)")) {

			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				count = rs.getInt(1);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return count;
	}

	public int getTodayVehicles() {

		int count = 0;

		try (Connection con = ConnectDB.getConnection();
				PreparedStatement ps = con.prepareStatement(

						"SELECT COUNT(*) FROM TITO_Data WHERE CAST(AssignTime AS DATE)=CAST(GETDATE() AS DATE)")) {

			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				count = rs.getInt(1);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return count;
	}

	public int getCompletedVehicles() {

		int count = 0;

		try (Connection con = ConnectDB.getConnection();
				PreparedStatement ps = con.prepareStatement(

						"SELECT COUNT(*) FROM TITO_Data WHERE Active=0 AND CAST(AssignTime AS DATE)=CAST(GETDATE() AS DATE)")) {

			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				count = rs.getInt(1);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return count;
	}

	public int getVehiclesInside() {

		int count = 0;

		try (Connection con = ConnectDB.getConnection();
				PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM TITO_Data WHERE Active=1")) {

			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				count = rs.getInt(1);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return count;
	}

	public int getPendingVehicles() {

		int count = 0;

		try (Connection con = ConnectDB.getConnection();
				PreparedStatement ps = con.prepareStatement(

						"SELECT COUNT(*) FROM TITO_Data WHERE Active=1 AND OutWeight IS NULL")) {

			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				count = rs.getInt(1);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return count;
	}

	public List<LocationVehicleDTO> getLocationVehicleCount() {

		List<LocationVehicleDTO> list = new ArrayList<>();

		try {

			Connection con = ConnectDB.getConnection();

			String sql = "SELECT L.LocationCode, L.LocationName, COUNT(T.VehicleNo) AS VehicleCount "
					+ "FROM LocationInfo L "
					+ "LEFT JOIN PathInfo P ON L.LocationCode = P.LocationCode AND P.Sequence = 1 "
					+ "LEFT JOIN TITO_Data T ON P.PathCode = T.PathCode AND T.Active = 1 "
					+ "GROUP BY L.LocationCode, L.LocationName " + "ORDER BY L.LocationName";

			PreparedStatement ps = con.prepareStatement(sql);

			ResultSet rs = ps.executeQuery();

			while (rs.next()) {

				LocationVehicleDTO dto = new LocationVehicleDTO();

				dto.setLocationCode(rs.getString("LocationCode"));
				dto.setLocationName(rs.getString("LocationName"));
				dto.setVehicleCount(rs.getInt("VehicleCount"));

				list.add(dto);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return list;
	}

	public List<VehicleDataModel> getActiveVehicles() {

		List<VehicleDataModel> list = new ArrayList<>();

		try (Connection con = ConnectDB.getConnection()) {

			String sql = "SELECT VehicleNo, GateSlipNo FROM TITO_Data WHERE Active = 1";

			PreparedStatement ps = con.prepareStatement(sql);
			ResultSet rs = ps.executeQuery();

			while (rs.next()) {

				VehicleDataModel model = new VehicleDataModel();

				model.setVehicleNo(rs.getString("VehicleNo"));
				model.setGateSlipNo(rs.getString("GateSlipNo"));

				list.add(model);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return list;
	}

	
	  public List<CardStatusModel> getVehicleStatus(String vehicleNo, String
	  gateSlipNo) {
	  
	  List<CardStatusModel> list = new ArrayList<>();
	  
	  try (Connection con = ConnectDB.getConnection()) {
	  
	  String sql = "SELECT p.LocationCode, " + "CASE " +
	  "   WHEN p.Sequence <= ISNULL(d.CompletedCount,0) THEN 'DONE' " +
	  "   ELSE 'PENDING' " + "END AS Status " + "FROM PathInfo p " +
	  "JOIN TITO_Data t ON p.PathCode = t.PathCode " + "LEFT JOIN ( " +
	  "   SELECT td.RFID_Tag, COUNT(*) CompletedCount " +
	  "   FROM TITO_Details td " +
	  "   JOIN TITO_Data tt ON td.RFID_Tag = tt.RFID_Tag " +
	  "   WHERE tt.VehicleNo = ? AND tt.GateSlipNo = ? " +
	  "   GROUP BY td.RFID_Tag " + ") d ON d.RFID_Tag = t.RFID_Tag " +
	  "WHERE t.VehicleNo = ? " + "AND t.GateSlipNo = ? " + "AND t.Active = 1 " +
	  "ORDER BY p.Sequence"; PreparedStatement ps = con.prepareStatement(sql);
	  
	  ps.setString(1, vehicleNo); ps.setString(2, gateSlipNo); ps.setString(3,
	  vehicleNo); ps.setString(4, gateSlipNo);
	  
	  ResultSet rs = ps.executeQuery();
	  
	  while (rs.next()) {
	  
	  CardStatusModel model = new CardStatusModel();
	  
	  model.setLocationCode(rs.getString("LocationCode"));
	  model.setStatus(rs.getString("Status"));
	  
	  list.add(model); }
	  
	  } catch (Exception e) { e.printStackTrace(); }
	  
	  return list; }
	 
	
	
	/*
	 * public List<CardStatusModel> getVehicleStatus(String vehicleNo, String
	 * gateSlipNo){
	 * 
	 * List<CardStatusModel> list = new ArrayList<>();
	 * 
	 * try(Connection con = ConnectDB.getConnection()){
	 * 
	 * String sql = "SELECT td.LocationCode, td.TimeStamp, " +
	 * "CASE WHEN td.TimeStamp IS NOT NULL THEN 'DONE' ELSE 'PENDING' END AS Status, "
	 * + "CASE " +
	 * "   WHEN LAG(td.TimeStamp) OVER (ORDER BY td.TimeStamp) IS NULL THEN NULL " +
	 * "   ELSE DATEDIFF(MINUTE, " +
	 * "       LAG(td.TimeStamp) OVER (ORDER BY td.TimeStamp), " +
	 * "       td.TimeStamp) " + "END AS TimeTaken " + "FROM TITO_Details td " +
	 * "JOIN TITO_Data t ON td.RFID_Tag = t.RFID_Tag " + "WHERE t.VehicleNo = ? " +
	 * "AND t.GateSlipNo = ? " + "ORDER BY td.TimeStamp";
	 * 
	 * PreparedStatement ps = con.prepareStatement(sql);
	 * 
	 * ps.setString(1, vehicleNo); ps.setString(2, gateSlipNo);
	 * 
	 * ResultSet rs = ps.executeQuery();
	 * 
	 * while(rs.next()){
	 * 
	 * CardStatusModel model = new CardStatusModel();
	 * 
	 * model.setLocationCode(rs.getString("LocationCode"));
	 * model.setStatus(rs.getString("Status"));
	 * model.setTimeTaken(rs.getInt("TimeTaken") + " min");
	 * 
	 * list.add(model); }
	 * 
	 * }catch(Exception e){ e.printStackTrace(); }
	 * 
	 * return list; }
	 */
	  
	  public Map<String, Integer> getVehicleCountLast7Days() {

		    Map<String, Integer> map = new LinkedHashMap<>();

		    try (Connection con = ConnectDB.getConnection()) {

		    	String sql =
		    		    "SELECT LEFT(DATENAME(WEEKDAY, AssignTime), 3) AS dayName, " +
		    		    "COUNT(*) AS total, " +
		    		    "CAST(AssignTime AS DATE) AS assignDate " +
		    		    "FROM TITO_Data " +
		    		    "WHERE AssignTime >= DATEADD(DAY, -6, CAST(GETDATE() AS DATE)) " +
		    		    "GROUP BY CAST(AssignTime AS DATE), DATENAME(WEEKDAY, AssignTime) " +
		    		    "ORDER BY assignDate";

		        PreparedStatement ps = con.prepareStatement(sql);
		        ResultSet rs = ps.executeQuery();

		        while (rs.next()) {
		            map.put(
		                rs.getString("dayName"),
		                rs.getInt("total")
		            );
		        }

		    } catch (Exception e) {
		        e.printStackTrace();
		    }

		    return map;
		}
}
