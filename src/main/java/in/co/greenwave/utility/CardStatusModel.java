package in.co.greenwave.utility;

public class CardStatusModel {
	private String locationCode;
    private String status;

    public String getLocationCode() {
        return locationCode;
    }

    public void setLocationCode(String locationCode) {
        this.locationCode = locationCode;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

	@Override
	public String toString() {
		return "CardStatusModel [locationCode=" + locationCode + ", status=" + status + "]";
	}
    
}
