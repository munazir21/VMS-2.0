package in.co.greenwave.service;

import java.util.List;

import javax.annotation.PostConstruct;

import in.co.greenwave.dao.LocationInfoDAO;
import in.co.greenwave.dao.PathInfoDAO;
import in.co.greenwave.model.LocationInfoModel;
import in.co.greenwave.model.PathInfoModel;

public class PathInfoService {

	
	 private final PathInfoDAO dao =new PathInfoDAO();
	 
	private List<PathInfoModel> pathInfo;
	//private PathInfoModel pathModelInfo;
		/*
		 * public void saveLocationInfo(PathInfoDAO loc) { dao.insertData(loc); }
		 */
	 
	
	
	 
	    public List<PathInfoModel> findAllPathInfo() {
	    	  List<PathInfoModel> allPathInfo = dao. findAllPathInfo();
	    	return allPathInfo;
	    }

	    
	       public PathInfoService() {
			super();
		}


		/*
		 * public PathInfoService(List<PathInfoModel> pathInfo, PathInfoModel
		 * pathModelInfo) { super(); this.pathInfo = pathInfo; this.pathModelInfo =
		 * pathModelInfo; }
		 */


		// public void deleteLocation(LocationInfoModel loc) {
	       /*     dao.deleteLocation(loc.getLocationCode());
	        }
	        public void update(LocationInfoModel loc) {
	            dao.updateLocation(loc);
	        }
*/
	 
	    public void  savePathInfo(PathInfoModel pathModelInfo) {
	    	System.out.println("saving PathInfo........................"+pathModelInfo);
	    	dao. savePathInfo( pathModelInfo);
	    }

	    
	    
		public List<PathInfoModel> getPathInf() {
			return pathInfo;
		}

		public void setPathInf(List<PathInfoModel> pathInf) {
			this.pathInfo = pathInf;
		}

		public PathInfoDAO getDao() {
			return dao;
		}


		public List<PathInfoModel> getPathsByEntryGate(String gateName) {

		    return dao.getPathsByEntryGate(gateName);
		}


		
	    
	    
}
