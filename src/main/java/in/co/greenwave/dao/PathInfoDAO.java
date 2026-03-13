package in.co.greenwave.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.faces.context.FacesContext;

import in.co.greenwave.model.LocationInfoModel;
import in.co.greenwave.model.PathInfoModel;

public class PathInfoDAO {

	ConnectDB conn = null;
	PreparedStatement prst = null;
	ResultSet rs = null;

	private PathInfoModel pathInfoModel;
	/*
	 * public List<PathInfoModel> findAllPathInfo() { List<PathInfoModel> list = new
	 * ArrayList<PathInfoModel>(); try (Connection con = ConnectDB.getConnection())
	 * { String sql = "SELECT * FROM  [dbo].[PathInfo]";
	 * 
	 * ResultSet rs = con.prepareStatement(sql).executeQuery();
	 * 
	 * while (rs.next()) { PathInfoModel loc = new PathInfoModel();
	 * loc.setPathCode(rs.getString("pathCode"));
	 * loc.setPathName(rs.getString("pathname"));
	 * loc.setCategory(rs.getString("category"));//setLocationCode(rs.getString(
	 * "locationCode")); loc.setSequence(rs.getInt("sequence"));
	 * loc.setLocationCode(rs.get); loc.setPlantCode(rs.getString("plantCode"));
	 * list.add(loc); } } catch (Exception e) { e.printStackTrace(); } return list;
	 * }
	 */

	public List<PathInfoModel> findAllPathInfo() {
		Map<String, PathInfoModel> map = new LinkedHashMap<>();

		String sql = "SELECT PathCode, PathName, Category, LocationCode, Sequence FROM PathInfo ORDER BY PathCode, Sequence";

		try (Connection con = ConnectDB.getConnection();
				PreparedStatement ps = con.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {

			while (rs.next()) {
				String pathCode = rs.getString("PathCode");

				PathInfoModel model = map.get(pathCode);
				System.out.println("modelmodelmodel" + model);
				if (model == null) {
					model = new PathInfoModel();
					model.setPathCode(pathCode);
					model.setPathName(rs.getString("PathName"));
					model.setCategory(rs.getString("Category"));
					model.setLocationCode(new ArrayList<>());
					map.put(pathCode, model);
				}

				model.getLocationCode().add(rs.getString("LocationCode"));
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return new ArrayList<>(map.values());
	}

	/*
	 * public void savePathInfo(PathInfoModel pathInfoModel) {
	 * System.out.println("pathInfoModelpathInfoModel" + pathInfoModel); String
	 * sqlInsert =
	 * "INSERT INTO PathInfo (PathCode, PathName, Category, LocationCode, PlantCode, Sequence) VALUES (?, ?, ?, ?, ?, ?)"
	 * ;
	 * 
	 * try (Connection con = ConnectDB.getConnection(); PreparedStatement insertStmt
	 * = con.prepareStatement(sqlInsert)) { int sequence = 1; for (String loc :
	 * pathInfoModel.getLocationCode()) { System.out.println("==================" +
	 * loc); insertStmt.setString(1, pathInfoModel.getPathCode());
	 * insertStmt.setString(2, pathInfoModel.getPathName()); insertStmt.setString(3,
	 * pathInfoModel.getCategory()); insertStmt.setString(4, loc);
	 * insertStmt.setString(5, pathInfoModel.getPlantCode()); insertStmt.setInt(6,
	 * sequence++); insertStmt.addBatch(); }
	 * 
	 * insertStmt.executeBatch();
	 * System.out.println("✅ Data inserted successfully for PathCode: " +
	 * pathInfoModel.getPathCode());
	 * 
	 * } catch (SQLException e) { e.printStackTrace();
	 * System.err.println("❌ Error inserting Path Info: " + e.getMessage()); } }
	 */
	
	
	public void savePathInfo(PathInfoModel pathInfoModel) {

	    System.out.println("pathInfoModelpathInfoModel " + pathInfoModel);

	    String sqlInsert = "INSERT INTO PathInfo (PathCode, PathName, Category, LocationCode, PlantCode, Sequence) "
	                     + "VALUES (?, ?, ?, ?, ?, ?)";

	    try (Connection con = ConnectDB.getConnection();
	         PreparedStatement insertStmt = con.prepareStatement(sqlInsert)) {

	        int sequence = 1;

	        for (String loc : pathInfoModel.getLocationCode()) {

	            insertStmt.setString(1, pathInfoModel.getPathCode());
	            insertStmt.setString(2, pathInfoModel.getPathName());
	            insertStmt.setString(3, pathInfoModel.getCategory());
	            insertStmt.setString(4, loc);
	            insertStmt.setString(5, pathInfoModel.getPlantCode());
	            insertStmt.setInt(6, sequence++);

	            insertStmt.addBatch();
	        }

	        insertStmt.executeBatch();

	        System.out.println("✅ Data inserted successfully for PathCode: " + pathInfoModel.getPathCode());

	        // 👤 GET LOGGED USER
	        String user = (String) FacesContext.getCurrentInstance()
	                .getExternalContext()
	                .getSessionMap()
	                .get("LOGGED_USER");

	        // 🧾 CREATE NEW DATA STRING
	        String newData = "PathCode=" + pathInfoModel.getPathCode()
	                + ", PathName=" + pathInfoModel.getPathName()
	                + ", Category=" + pathInfoModel.getCategory()
	                + ", Plant=" + pathInfoModel.getPlantCode()
	                + ", Locations=" + pathInfoModel.getLocationCode();

	        // 📊 INSERT AUDIT LOG
	        String auditSql = "INSERT INTO VMS_AUDIT_LOG "
	                + "(MODULE_NAME, ACTION_TYPE, RECORD_ID, ACTION_BY, ACTION_TIME, OLD_DATA, NEW_DATA) "
	                + "VALUES (?, ?, ?, ?, GETDATE(), ?, ?)";

	        PreparedStatement auditPs = con.prepareStatement(auditSql);

	        auditPs.setString(1, "Path");
	        auditPs.setString(2, "INSERT");
	        auditPs.setString(3, pathInfoModel.getPathCode());
	        auditPs.setString(4, user);
	        auditPs.setString(5, null);
	        auditPs.setString(6, newData);

	        auditPs.executeUpdate();

	        System.out.println("📝 Audit log inserted for Path insert");

	    } catch (SQLException e) {
	        e.printStackTrace();
	        System.err.println("❌ Error inserting Path Info: " + e.getMessage());
	    }
	}
	

public List<PathInfoModel> getPathsByEntryGate(String gateName) {

    List<PathInfoModel> pathList = new ArrayList<>();

    try (Connection con = ConnectDB.getConnection()) {

        String sql = "SELECT * FROM PathInfo "
                   + "WHERE LocationCode = ? AND Sequence = 1";

        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, gateName);

        ResultSet rs = ps.executeQuery();

        while (rs.next()) {

            PathInfoModel path = new PathInfoModel();

            path.setPathCode(rs.getString("PathCode"));
            path.setPathName(rs.getString("PathName"));
            path.setCategory(rs.getString("Category"));
            path.setSequence(rs.getInt("Sequence"));
            //path.setLocationCode(rs.getString("LocationCode"));

            pathList.add(path);
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return pathList;
}
	

}
