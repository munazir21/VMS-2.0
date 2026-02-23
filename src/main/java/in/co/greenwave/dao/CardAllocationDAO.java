package in.co.greenwave.dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import in.co.greenwave.model.PlantModel;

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




}
