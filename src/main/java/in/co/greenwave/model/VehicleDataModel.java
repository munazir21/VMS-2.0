package in.co.greenwave.model;

import java.util.List;

public class VehicleDataModel {

	
	  private String gateSlipNo;
	    private String vehicleType;
	    private String plantCode;
	    private String vehicleNo;
       private List<String> getPlantCode;
       
       
	    // ====== Getters & Setters ======

       
	    public List<String> getGetPlantCode() {
		return getPlantCode;
	}
	    

	public void setGetPlantCode(List<String> getPlantCode) {
		this.getPlantCode = getPlantCode;
	}

		public String getGateSlipNo() {
	        return gateSlipNo;
	    }

	    public void setGateSlipNo(String gateSlipNo) {
	        this.gateSlipNo = gateSlipNo;
	    }

	    public String getVehicleType() {
	        return vehicleType;
	    }

	    public void setVehicleType(String vehicleType) {
	        this.vehicleType = vehicleType;
	    }

	    public String getPlantCode() {
	        return plantCode;
	    }

	    public void setPlantCode(String plantCode) {
	        this.plantCode = plantCode;
	    }

	    public String getVehicleNo() {
	        return vehicleNo;
	    }

	    public void setVehicleNo(String vehicleNo) {
	        this.vehicleNo = vehicleNo;
	    }

	    // ====== Button Action ======
	    public void fetchDetails() {
	        System.out.println("Gate Slip No : " + gateSlipNo);
	        System.out.println("Vehicle Type : " + vehicleType);
	        System.out.println("Plant Code   : " + plantCode);
	        System.out.println("Vehicle No   : " + vehicleNo);
	    }


		public VehicleDataModel(String gateSlipNo, String vehicleType, String plantCode, String vehicleNo
				) {
			super();
			this.gateSlipNo = gateSlipNo;
			this.vehicleType = vehicleType;
			this.plantCode = plantCode;
			this.vehicleNo = vehicleNo;
			
		}


		public VehicleDataModel() {
			super();
		}
	    
	    
}
