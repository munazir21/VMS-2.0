package in.co.greenwave.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import in.co.greenwave.model.DeallocationApiModel;
import in.co.greenwave.model.GateApiModel;
import in.co.greenwave.model.GateApiModel.MultiMaterialDetail;
import in.co.greenwave.model.PathInfoModel;
import in.co.greenwave.model.PlantModel;
import in.co.greenwave.model.VehicleDataModel;
import in.co.greenwave.utility.CardStatusModel;

public class CardAllocationDAO {

	List<PlantModel> codeList = new ArrayList<>();

	public List<PlantModel> findAllPlants() {
		try (Connection con = ConnectDB.getConnection()) {
			String sql = "SELECT PlantCode, PlantName FROM PlantDetails";
			ResultSet rs = con.prepareStatement(sql).executeQuery();

			while (rs.next()) {
				PlantModel loc = new PlantModel();
				loc.setPlantCode(rs.getString("PlantCode"));
				loc.setPlantName(rs.getString("PlantName"));
				codeList.add(loc);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return codeList;
	}

	/*
	 * plain insert the data into tito_data table public boolean
	 * insertTitoData(GateApiModel apiResponse, String rfidTag, String pathCode,
	 * String unit, String plantCode, String userName) {
	 * 
	 * try (Connection con = ConnectDB.getConnection()) {
	 * 
	 * String sql = "INSERT INTO TITO_Data " +
	 * "(GateSlipNo, RFID_Tag, PathCode, Active, VehicleType, " +
	 * "InWeight, OutWeight, Unit, VehicleNo, DriverName, " +
	 * "MatType, AssignTime, PlantCode, CreatedBy) " +
	 * "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
	 * 
	 * PreparedStatement ps = con.prepareStatement(sql);
	 * 
	 * ps.setString(1, apiResponse.getGATESLIP()); ps.setString(2, rfidTag);
	 * ps.setString(3, pathCode); ps.setBoolean(4, true); ps.setString(5,
	 * apiResponse.getVEHTYPE()); ps.setDouble(6, 0); ps.setDouble(7, 0);
	 * ps.setString(8, unit); ps.setString(9, apiResponse.getVEHICLE());
	 * ps.setString(10, apiResponse.getDRIVERNAME()); ps.setString(11,
	 * apiResponse.getMATTYPE()); ps.setTimestamp(12, new
	 * Timestamp(System.currentTimeMillis())); ps.setString(13, plantCode);
	 * 
	 * // ⭐ USER INSERT ps.setString(14, userName);
	 * 
	 * ps.executeUpdate();
	 * 
	 * return true;
	 * 
	 * } catch (Exception e) { e.printStackTrace(); }
	 * 
	 * return false; }
	 */

	public boolean insertTitoData(GateApiModel apiResponse, String rfidTag, String pathCode, String unit,
			String plantCode, String userName) {

		try (Connection con = ConnectDB.getConnection()) {

			con.setAutoCommit(false);

			// 1️⃣ Insert into TITO_Data
			String sql = "INSERT INTO TITO_Data " + "(GateSlipNo, RFID_Tag, PathCode, Active, VehicleType, "
					+ "InWeight, OutWeight, Unit, VehicleNo, DriverName, "
					+ "MatType, AssignTime, PlantCode, CreatedBy) " + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

			PreparedStatement ps = con.prepareStatement(sql);

			ps.setString(1, apiResponse.getGATESLIP());
			ps.setString(2, rfidTag);
			ps.setString(3, pathCode);
			ps.setBoolean(4, true);
			ps.setString(5, apiResponse.getVEHTYPE());
			ps.setNull(6, java.sql.Types.DOUBLE);
			ps.setNull(7, java.sql.Types.DOUBLE);
			ps.setNull(8, java.sql.Types.DOUBLE);
			ps.setString(9, apiResponse.getVEHICLE());
			ps.setString(10, apiResponse.getDRIVERNAME());
			ps.setString(11, apiResponse.getMATTYPE());
			ps.setTimestamp(12, new Timestamp(System.currentTimeMillis()));
			ps.setString(13, plantCode);
			ps.setString(14, userName);

			ps.executeUpdate();

			// 2️⃣ Get FIRST step of path
			String pathSql = "SELECT TOP 1 LocationCode " + "FROM PathInfo WHERE PathCode = ? " + "ORDER BY Sequence";

			PreparedStatement pathStmt = con.prepareStatement(pathSql);
			pathStmt.setString(1, pathCode);

			ResultSet rs = pathStmt.executeQuery();

			if (rs.next()) {

				String firstLocation = rs.getString("LocationCode");

				// 3️⃣ Insert first location into TITO_Details
				String detailSql = "INSERT INTO TITO_Details "
						+ "(GateSlip, RFID_Tag, LocationCode, TimeStamp, processed) " + "VALUES (?,?,?,?,?)";

				PreparedStatement detailStmt = con.prepareStatement(detailSql);

				detailStmt.setString(1, apiResponse.getGATESLIP());
				detailStmt.setString(2, rfidTag);
				detailStmt.setString(3, firstLocation);
				detailStmt.setTimestamp(4, new Timestamp(System.currentTimeMillis()));
				detailStmt.setInt(5, 0);

				detailStmt.executeUpdate();
			}

			con.commit();

			return true;

		} catch (Exception e) {
			e.printStackTrace();
		}

		return false;
	}

	/*
	 * public List<CardStatusModel> getCardStatus(String tag) {
	 * 
	 * List<CardStatusModel> list = new ArrayList<>();
	 * 
	 * Connection con = null; PreparedStatement ps = null; ResultSet rs = null;
	 * 
	 * try {
	 * 
	 * con = ConnectDB.getConnection();
	 * 
	 * String sql = "SELECT p.LocationCode, " +
	 * "CASE WHEN d.LocationCode IS NULL THEN 'PENDING' ELSE 'DONE' END AS Status "
	 * + "FROM PathInfo p " + "JOIN TITO_Data t ON p.PathCode = t.PathCode " +
	 * "LEFT JOIN TITO_Details d ON d.LocationCode = p.LocationCode AND d.RFID_Tag = t.RFID_Tag "
	 * + "WHERE t.RFID_Tag = ? " + "ORDER BY p.Sequence";
	 * 
	 * ps = con.prepareStatement(sql); ps.setString(1, tag);
	 * 
	 * rs = ps.executeQuery();
	 * 
	 * while (rs.next()) {
	 * 
	 * CardStatusModel model = new CardStatusModel();
	 * 
	 * model.setLocationCode(rs.getString("LocationCode"));
	 * model.setStatus(rs.getString("Status"));
	 * 
	 * list.add(model); }
	 * 
	 * } catch (Exception e) { e.printStackTrace(); }
	 * 
	 * return list; }
	 */

	public void insertMaterialDetails(String gateSlip, List<MultiMaterialDetail> materials) {

		try (Connection con = ConnectDB.getConnection()) {

			String sql = "INSERT INTO TITO_MatDetails " + "(GateSlipNo, MatCode, MatDesc, Qty, Runjob, Unit) "
					+ "VALUES (?, ?, ?, ?, ?, ?)";

			PreparedStatement ps = con.prepareStatement(sql);

			for (MultiMaterialDetail m : materials) {

				ps.setString(1, gateSlip);
				ps.setString(2, m.getMATNR());
				ps.setString(3, m.getMAKTX());
				ps.setDouble(4, m.getLFIMG());
				ps.setString(5, ""); // if available
				ps.setString(6, m.getMEINS());

				ps.addBatch();
			}

			ps.executeBatch();

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/*
	 * public boolean deallocateCard(String tag){
	 * 
	 * try(Connection con = ConnectDB.getConnection()){
	 * 
	 * 1️⃣ Get PathCode String pathSql =
	 * "SELECT PathCode FROM TITO_Data WHERE RFID_Tag=? AND Active=1";
	 * 
	 * PreparedStatement ps1 = con.prepareStatement(pathSql); ps1.setString(1, tag);
	 * 
	 * ResultSet rs1 = ps1.executeQuery();
	 * 
	 * if(!rs1.next()){ return false; }
	 * 
	 * String pathCode = rs1.getString("PathCode");
	 * 
	 * 
	 * 2️⃣ Total locations in path String totalSql =
	 * "SELECT COUNT(*) FROM PathInfo WHERE PathCode=?";
	 * 
	 * PreparedStatement ps2 = con.prepareStatement(totalSql); ps2.setString(1,
	 * pathCode);
	 * 
	 * ResultSet rs2 = ps2.executeQuery(); rs2.next();
	 * 
	 * int totalLocations = rs2.getInt(1);
	 * 
	 * 
	 * 3️⃣ Completed locations String doneSql =
	 * "SELECT COUNT(*) FROM TITO_Details WHERE RFID_Tag=?";
	 * 
	 * PreparedStatement ps3 = con.prepareStatement(doneSql); ps3.setString(1, tag);
	 * 
	 * ResultSet rs3 = ps3.executeQuery(); rs3.next();
	 * 
	 * int completed = rs3.getInt(1);
	 * 
	 * 
	 * 4️⃣ Check last location reached if(completed == totalLocations){
	 * 
	 * String updateSql = "UPDATE TITO_Data SET Active=0 WHERE RFID_Tag=?";
	 * 
	 * PreparedStatement ps4 = con.prepareStatement(updateSql); ps4.setString(1,
	 * tag);
	 * 
	 * ps4.executeUpdate();
	 * 
	 * return true; }
	 * 
	 * return false;
	 * 
	 * }catch(Exception e){ e.printStackTrace(); }
	 * 
	 * return false; }
	 */

	/*
	 * public boolean deallocateCard(String tag) {
	 * 
	 * try (Connection con = ConnectDB.getConnection()) {
	 * 
	 * 1️⃣ Get PathCode String pathSql =
	 * "SELECT PathCode, GateSlipNo FROM TITO_Data WHERE RFID_Tag=? AND Active=1";
	 * 
	 * PreparedStatement ps1 = con.prepareStatement(pathSql); ps1.setString(1, tag);
	 * 
	 * ResultSet rs1 = ps1.executeQuery();
	 * 
	 * if (!rs1.next()) { return false; }
	 * 
	 * String pathCode = rs1.getString("PathCode"); String gateSlip =
	 * rs1.getString("GateSlipNo");
	 * 
	 * 2️⃣ Get all path locations ordered String pathLocSql =
	 * "SELECT LocationCode FROM PathInfo WHERE PathCode=? ORDER BY Sequence";
	 * 
	 * PreparedStatement ps2 = con.prepareStatement(pathLocSql); ps2.setString(1,
	 * pathCode);
	 * 
	 * ResultSet rs2 = ps2.executeQuery();
	 * 
	 * List<String> locations = new ArrayList<>();
	 * 
	 * while (rs2.next()) { locations.add(rs2.getString("LocationCode")); }
	 * 
	 * if (locations.size() < 2) { return false; }
	 * 
	 * String firstLocation = locations.get(0); String secondLastLocation =
	 * locations.get(locations.size() - 2); String lastLocation =
	 * locations.get(locations.size() - 1);
	 * 
	 * 3️⃣ Check completed locations String doneSql =
	 * "SELECT LocationCode FROM TITO_Details WHERE RFID_Tag=? AND GateSlip=?";
	 * 
	 * PreparedStatement ps3 = con.prepareStatement(doneSql);
	 * 
	 * ps3.setString(1, tag); ps3.setString(2, gateSlip);
	 * 
	 * ResultSet rs3 = ps3.executeQuery();
	 * 
	 * List<String> completed = new ArrayList<>();
	 * 
	 * while (rs3.next()) { completed.add(rs3.getString("LocationCode")); }
	 * 
	 * 4️⃣ Check if second last location completed if
	 * (!completed.contains(secondLastLocation)) { return false; }
	 * 
	 * 5️⃣ Check if first and last location same (MG) if
	 * (!firstLocation.equals(lastLocation)) { return false; }
	 * 
	 * 6️⃣ Insert exit gate scan
	 * 
	 * String insertSql =
	 * "INSERT INTO TITO_Details (GateSlip, RFID_Tag, LocationCode, TimeStamp, processed) "
	 * + "VALUES (?,?,?,?,?)";
	 * 
	 * PreparedStatement ps4 = con.prepareStatement(insertSql);
	 * 
	 * ps4.setString(1, gateSlip); ps4.setString(2, tag); ps4.setString(3,
	 * lastLocation); ps4.setTimestamp(4, new
	 * java.sql.Timestamp(System.currentTimeMillis())); ps4.setInt(5, 1);
	 * 
	 * ps4.executeUpdate();
	 * 
	 * 7️⃣ Deallocate card
	 * 
	 * String updateSql = "UPDATE TITO_Data SET Active=0 WHERE RFID_Tag=?";
	 * 
	 * PreparedStatement ps5 = con.prepareStatement(updateSql); ps5.setString(1,
	 * tag);
	 * 
	 * ps5.executeUpdate();
	 * 
	 * return true;
	 * 
	 * } catch (Exception e) { e.printStackTrace(); }
	 * 
	 * return false; }
	 */

	/*  this is new best card delation method
	 * public boolean deallocateCard(String tag, String user) {
	 * 
	 * try (Connection con = ConnectDB.getConnection()) {
	 * 
	 * 1️⃣ Get PathCode + GateSlip String pathSql =
	 * "SELECT PathCode, GateSlipNo FROM TITO_Data WHERE RFID_Tag=? AND Active=1";
	 * 
	 * PreparedStatement ps1 = con.prepareStatement(pathSql); ps1.setString(1, tag);
	 * 
	 * ResultSet rs1 = ps1.executeQuery();
	 * 
	 * if (!rs1.next()) { return false; }
	 * 
	 * String pathCode = rs1.getString("PathCode"); String gateSlip =
	 * rs1.getString("GateSlipNo");
	 * 
	 * 2️⃣ Get Full Path String pathLocSql =
	 * "SELECT LocationCode FROM PathInfo WHERE PathCode=? ORDER BY Sequence";
	 * 
	 * PreparedStatement ps2 = con.prepareStatement(pathLocSql); ps2.setString(1,
	 * pathCode);
	 * 
	 * ResultSet rs2 = ps2.executeQuery();
	 * 
	 * List<String> locations = new ArrayList<>();
	 * 
	 * while (rs2.next()) { locations.add(rs2.getString("LocationCode")); }
	 * 
	 * if (locations.size() < 2) { return false; }
	 * 
	 * String firstLocation = locations.get(0); // MG_02 String secondLastLocation =
	 * locations.get(locations.size() - 2); // WB_02 String lastLocation =
	 * locations.get(locations.size() - 1); // MG_02
	 * 
	 * 3️⃣ Get completed locations String doneSql =
	 * "SELECT LocationCode FROM TITO_Details WHERE RFID_Tag=? AND GateSlip=?";
	 * 
	 * PreparedStatement ps3 = con.prepareStatement(doneSql); ps3.setString(1, tag);
	 * ps3.setString(2, gateSlip);
	 * 
	 * ResultSet rs3 = ps3.executeQuery();
	 * 
	 * List<String> completed = new ArrayList<>();
	 * 
	 * while (rs3.next()) { completed.add(rs3.getString("LocationCode")); }
	 * 
	 * 4️⃣ Get latest scanned location (IMPORTANT) String lastScannedLocation =
	 * null;
	 * 
	 * String lastLocSql =
	 * "SELECT TOP 1 LocationCode FROM TITO_Details WHERE RFID_Tag=? AND GateSlip=? ORDER BY TimeStamp DESC"
	 * ;
	 * 
	 * PreparedStatement psLast = con.prepareStatement(lastLocSql);
	 * psLast.setString(1, tag); psLast.setString(2, gateSlip);
	 * 
	 * ResultSet rsLast = psLast.executeQuery();
	 * 
	 * if (rsLast.next()) { lastScannedLocation = rsLast.getString("LocationCode");
	 * }
	 * 
	 * ================= VALIDATION =================
	 * 
	 * // ✅ Must reach WB_02 (second last) if
	 * (!completed.contains(secondLastLocation)) {
	 * System.out.println("❌ Vehicle did NOT reach second last location (WB_02)");
	 * return false; }
	 * 
	 * // ✅ Must currently be at MG_02 (exit gate) if
	 * (!lastLocation.equals(lastScannedLocation)) {
	 * System.out.println("❌ Vehicle NOT at exit gate (MG_02)"); return false; }
	 * 
	 * // ✅ Safety: Entry and Exit should be same gate if
	 * (!firstLocation.equals(lastLocation)) {
	 * System.out.println("❌ Entry and Exit gate mismatch"); return false; }
	 * 
	 * 5️⃣ Insert EXIT scan (optional if already scanned) String insertSql =
	 * "INSERT INTO TITO_Details (GateSlip, RFID_Tag, LocationCode, TimeStamp, processed) VALUES (?,?,?,?,?)"
	 * ;
	 * 
	 * PreparedStatement ps4 = con.prepareStatement(insertSql);
	 * 
	 * ps4.setString(1, gateSlip); ps4.setString(2, tag); ps4.setString(3,
	 * lastLocation); ps4.setTimestamp(4, new
	 * java.sql.Timestamp(System.currentTimeMillis())); ps4.setInt(5, 1);
	 * 
	 * ps4.executeUpdate();
	 * 
	 * 6️⃣ Deallocate card String updateSql = "UPDATE TITO_Data " +
	 * "SET Active=0, DeallocatedBy=?, DeallocatedTime=GETDATE() " +
	 * "WHERE RFID_Tag=?";
	 * 
	 * PreparedStatement ps5 = con.prepareStatement(updateSql);
	 * 
	 * ps5.setString(1, user); ps5.setString(2, tag);
	 * 
	 * ps5.executeUpdate();
	 * 
	 * System.out.println("✅ Card Deallocated Successfully");
	 * 
	 * return true;
	 * 
	 * } catch (Exception e) { e.printStackTrace(); }
	 * 
	 * return false; }
	 */
	public boolean deallocateCard(String tag, String user,
            String inWeight, String outWeight, String unit) {
		  // you must fetch
		
		try (Connection con = ConnectDB.getConnection()) {

			/* 1️⃣ Get PathCode */
			String pathSql = "SELECT PathCode, GateSlipNo FROM TITO_Data WHERE RFID_Tag=? AND Active=1";

			PreparedStatement ps1 = con.prepareStatement(pathSql);
			ps1.setString(1, tag);

			ResultSet rs1 = ps1.executeQuery();

			if (!rs1.next()) {
				return false;
			}

			String pathCode = rs1.getString("PathCode");
			String gateSlip = rs1.getString("GateSlipNo");
		       // String vehicleType1 = rs1.getString("vehicleType");
		       // System.out.println("vehicleType1"+vehicleType1);
		        

			/* 2️⃣ Get Path Locations */
			String pathLocSql = "SELECT LocationCode FROM PathInfo WHERE PathCode=? ORDER BY Sequence";

			PreparedStatement ps2 = con.prepareStatement(pathLocSql);
			ps2.setString(1, pathCode);

			ResultSet rs2 = ps2.executeQuery();

			List<String> locations = new ArrayList<>();

			while (rs2.next()) {
				locations.add(rs2.getString("LocationCode"));
			}

			if (locations.size() < 2) {
				return false;
			}

			String firstLocation = locations.get(0);
			String secondLastLocation = locations.get(locations.size() - 2);
			String lastLocation = locations.get(locations.size() - 1);

			/* 3️⃣ Completed Locations */
			String doneSql = "SELECT LocationCode FROM TITO_Details WHERE RFID_Tag=? AND GateSlip=?";

			PreparedStatement ps3 = con.prepareStatement(doneSql);
			ps3.setString(1, tag);
			ps3.setString(2, gateSlip);

			ResultSet rs3 = ps3.executeQuery();

			List<String> completed = new ArrayList<>();

			while (rs3.next()) {
				completed.add(rs3.getString("LocationCode"));
			}

			/* 4️⃣ Validation */
			if (!completed.contains(secondLastLocation)) {
				return false;
			}

			if (!firstLocation.equals(lastLocation)) {
				return false;
			}

			/* 5️⃣ Insert EXIT scan */
			String insertSql = "INSERT INTO TITO_Details (GateSlip, RFID_Tag, LocationCode, TimeStamp, processed) VALUES (?,?,?,?,?)";

			PreparedStatement ps4 = con.prepareStatement(insertSql);

			ps4.setString(1, gateSlip);
			ps4.setString(2, tag);
			ps4.setString(3, lastLocation);
			ps4.setTimestamp(4, new java.sql.Timestamp(System.currentTimeMillis()));
			ps4.setInt(5, 1);

			ps4.executeUpdate();
	
			 String update = "UPDATE TITO_Data SET Active=0, " +
                     "InWeight=?, OutWeight=?, Unit=?, " +
                     "DeallocatedBy=?, DeallocatedTime=GETDATE() " +
                     "WHERE RFID_Tag=?";

	        
			/* 6️⃣ Deallocate WITH USER INFO */

			PreparedStatement ps5 = con.prepareStatement(update);

			ps5.setString(1, inWeight);
			ps5.setString(2, outWeight);
			ps5.setString(3, unit);
			ps5.setString(4, user);
			ps5.setString(5, tag);

	        ps5.executeUpdate();
	        /* 7️⃣ UPDATE TAG STATUS (FREE CARD) */

	        String tagUpdate = "UPDATE TagBank SET Status=0 WHERE RFID_Tag=?";

	        PreparedStatement ps6 = con.prepareStatement(tagUpdate);

	        ps6.setString(1, tag);

	        ps6.executeUpdate();
			return true;

		} catch (Exception e) {
			e.printStackTrace();
		}

		return false;
	}

	/*
	 * public List<CardStatusModel> getCardStatus(String tag) {
	 * 
	 * List<CardStatusModel> list = new ArrayList<>();
	 * 
	 * try (Connection con = ConnectDB.getConnection()) {
	 * 
	 * 1 Get PathCode String pathSql =
	 * "SELECT PathCode FROM TITO_Data WHERE RFID_Tag=?";
	 * 
	 * PreparedStatement ps1 = con.prepareStatement(pathSql); ps1.setString(1, tag);
	 * 
	 * ResultSet rs1 = ps1.executeQuery();
	 * 
	 * if (!rs1.next()) { return list; }
	 * 
	 * String pathCode = rs1.getString("PathCode");
	 * 
	 * 2 Get all locations of path String pathLocSql =
	 * "SELECT LocationCode FROM PathInfo WHERE PathCode=? ORDER BY Sequence";
	 * 
	 * PreparedStatement ps2 = con.prepareStatement(pathLocSql); ps2.setString(1,
	 * pathCode);
	 * 
	 * ResultSet rs2 = ps2.executeQuery();
	 * 
	 * List<String> allLocations = new ArrayList<>();
	 * 
	 * while (rs2.next()) { allLocations.add(rs2.getString("LocationCode")); }
	 * 
	 * 3 Get completed locations String doneSql =
	 * "SELECT LocationCode FROM TITO_Details WHERE RFID_Tag=?";
	 * 
	 * PreparedStatement ps3 = con.prepareStatement(doneSql); ps3.setString(1, tag);
	 * 
	 * ResultSet rs3 = ps3.executeQuery();
	 * 
	 * List<String> doneLocations = new ArrayList<>();
	 * 
	 * while (rs3.next()) { doneLocations.add(rs3.getString("LocationCode")); }
	 * 
	 * 4 Compare in Java for (String loc : allLocations) {
	 * 
	 * CardStatusModel model = new CardStatusModel();
	 * 
	 * model.setLocationCode(loc);
	 * 
	 * if (doneLocations.contains(loc)) { model.setStatus("DONE"); } else {
	 * model.setStatus("PENDING"); }
	 * 
	 * list.add(model); }
	 * 
	 * } catch (Exception e) { e.printStackTrace(); }
	 * 
	 * return list; }
	 */
	public List<CardStatusModel> getCardStatus(String tag) {

		List<CardStatusModel> list = new ArrayList<>();

		if (tag == null || tag.trim().isEmpty()) {
			System.out.println("Tag is null or empty");
			return list;
		}

		tag = tag.trim().toUpperCase();

		System.out.println("Fetching card status for tag: " + tag);

		try (Connection con = ConnectDB.getConnection()) {

			String sql = "SELECT p.LocationCode, " + "CASE "
					+ "   WHEN p.Sequence <= ISNULL(d.CompletedCount,0) THEN 'DONE' " + "   ELSE 'PENDING' "
					+ "END AS Status " + "FROM PathInfo p " + "JOIN TITO_Data t ON p.PathCode = t.PathCode "
					+ "LEFT JOIN ( " + "   SELECT RFID_Tag, COUNT(*) CompletedCount " + "   FROM TITO_Details "
					+ "   WHERE RFID_Tag = ? " + "   GROUP BY RFID_Tag " + ") d ON d.RFID_Tag = t.RFID_Tag "
					+ "WHERE t.RFID_Tag = ? " + "AND t.Active = 1 " + "ORDER BY p.Sequence";

			PreparedStatement ps = con.prepareStatement(sql);

			ps.setString(1, tag);
			ps.setString(2, tag);

			ResultSet rs = ps.executeQuery();

			while (rs.next()) {

				CardStatusModel model = new CardStatusModel();

				model.setLocationCode(rs.getString("LocationCode"));
				model.setStatus(rs.getString("Status"));

				list.add(model);
			}

			System.out.println("Total status rows fetched: " + list.size());

		} catch (Exception e) {
			e.printStackTrace();
		}

		return list;
	}

	public boolean isCardActive(String tag) {

		try (Connection con = ConnectDB.getConnection()) {

			String sql = "SELECT 1 FROM TITO_Data WHERE RFID_Tag=? AND Active=1";

			PreparedStatement ps = con.prepareStatement(sql);
			ps.setString(1, tag);

			ResultSet rs = ps.executeQuery();

			return rs.next();

		} catch (Exception e) {
			e.printStackTrace();
		}

		return false;
	}

	public boolean isTagRegistered(String tagId) {

		boolean exists = false;

		try (Connection con = ConnectDB.getConnection()) {

			String sql = "SELECT COUNT(*) FROM TAG_BANK WHERE TAG_ID = ?";

			PreparedStatement ps = con.prepareStatement(sql);
			ps.setString(1, tagId);

			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				exists = rs.getInt(1) > 0;
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return exists;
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

	public List<CardStatusModel> getVehicleStatus(String vehicleNo, String gateSlipNo) {

		List<CardStatusModel> list = new ArrayList<>();

		try (Connection con = ConnectDB.getConnection()) {

			String sql = "SELECT p.LocationCode, " + "CASE "
					+ "   WHEN p.Sequence <= ISNULL(d.CompletedCount,0) THEN 'DONE' " + "   ELSE 'PENDING' "
					+ "END AS Status " + "FROM PathInfo p " + "JOIN TITO_Data t ON p.PathCode = t.PathCode "
					+ "LEFT JOIN ( " + "   SELECT RFID_Tag, COUNT(*) CompletedCount " + "   FROM TITO_Details td "
					+ "   JOIN TITO_Data tt ON td.RFID_Tag = tt.RFID_Tag "
					+ "   WHERE tt.VehicleNo = ? AND tt.GateSlipNo = ? " + "   GROUP BY RFID_Tag "
					+ ") d ON d.RFID_Tag = t.RFID_Tag " + "WHERE t.VehicleNo = ? " + "AND t.GateSlipNo = ? "
					+ "AND t.Active = 1 " + "ORDER BY p.Sequence";

			PreparedStatement ps = con.prepareStatement(sql);

			ps.setString(1, vehicleNo);
			ps.setString(2, gateSlipNo);
			ps.setString(3, vehicleNo);
			ps.setString(4, gateSlipNo);

			ResultSet rs = ps.executeQuery();

			while (rs.next()) {

				CardStatusModel model = new CardStatusModel();

				model.setLocationCode(rs.getString("LocationCode"));
				model.setStatus(rs.getString("Status"));

				list.add(model);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return list;
	}
}
