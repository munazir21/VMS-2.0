package in.co.greenwave.service;

import java.util.List;

import in.co.greenwave.dao.LocationInfoDAO;
import in.co.greenwave.model.LocationInfoModel;

public class LocationInfoService {

	 private final LocationInfoDAO dao = new LocationInfoDAO();

	    
	 
	 
	 
	 public void saveLocationInfo(LocationInfoModel loc) {
	        dao.insertData(loc);
	    }

	    public List<LocationInfoModel> findAllLocation() {
	        return dao.findAllLocation();
	    }
	        public void deleteLocation(LocationInfoModel loc) {
	            dao.deleteLocation(loc.getLocationCode());
	        }
	        public void updateLocationInfo(LocationInfoModel loc) {
	            dao.updateLocation(loc);
	        }

	    
}

