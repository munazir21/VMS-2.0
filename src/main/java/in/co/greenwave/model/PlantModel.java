package in.co.greenwave.model;

public class PlantModel {

	
	 private String plantCode;
	    private String plantName;

	    public String getPlantCode() {
	        return plantCode;
	    }

	    public void setPlantCode(String plantCode) {
	        this.plantCode = plantCode;
	    }

	    public String getPlantName() {
	        return plantName;
	    }

	    public void setPlantName(String plantName) {
	        this.plantName = plantName;
	    }

		@Override
		public String toString() {
			return "PlantModel [plantCode=" + plantCode + ", plantName=" + plantName + "]";
		}
	    
	    
}
