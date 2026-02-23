package in.co.greenwave.model;

import java.io.Serializable;
import java.util.List;

public class PathInfoModel  implements  Serializable{

	
	
	/**
	 
	 * 
	 */
	
	private static final long serialVersionUID = 1L;
	
	
	private String pathCode;
    private String pathName;
    private String category;
    private int sequence;
    private List<String> locationCode;
    private String plantCode;

	public PathInfoModel() {
		super();
	}
	
	public PathInfoModel(String pathCode, String pathName, String category, int sequence, List<String> locationCode,
			String plantCode) {
		super();
		this.pathCode = pathCode;
		this.pathName = pathName;
		this.category = category;
		this.sequence = sequence;
		this.locationCode = locationCode;
		this.plantCode = plantCode;
	}
	
	
	
	public String getPathCode() {
		return pathCode;
	}
	public void setPathCode(String pathCode) {
		this.pathCode = pathCode;
	}
	public String getPathName() {
		return pathName;
	}
	public void setPathName(String pathName) {
		this.pathName = pathName;
	}
	public String getCategory() {
		return category;
	}
	public void setCategory(String category) {
		this.category = category;
	}
	public int getSequence() {
		return sequence;
	}
	public void setSequence(int sequence) {
		this.sequence = sequence;
	}
	public List<String> getLocationCode() {
		return locationCode;
	}
	public void setLocationCode(List<String> locationCode) {
		this.locationCode = locationCode;
	}
	public String getPlantCode() {
		return plantCode;
	}
	public void setPlantCode(String plantCode) {
		this.plantCode = plantCode;
	}
	
	
	
	
	@Override
	public String toString() {
		return "PathInfoModel [pathCode=" + pathCode + ", pathName=" + pathName + ", category=" + category
				+ ", sequence=" + sequence + ", locationCode=" + locationCode + ", plantCode=" + plantCode + "]";
	}

    
	
	
    
    
    
    
}
