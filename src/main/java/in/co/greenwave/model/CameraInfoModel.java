package in.co.greenwave.model;


public class CameraInfoModel {

	
	private String camCode ="";
	private String ip;
	private String locationCode= "";
	private boolean active;
	private String description; 
	private String userId;
	private String password;
	
	private LocationInfoModel locationInfo;

	
	
	
	
	
	public CameraInfoModel() {
		super();
	}

	public CameraInfoModel(String camCode, String ip, String locationCode, boolean active, String description,
			String userId, String password) {
		super();
		this.camCode = camCode;
		this.ip = ip;
		this.locationCode = locationCode;
		this.active = active;
		this.description = description;
		this.userId = userId;
		this.password = password;
	}
	

	public String getCamCode() {
		return camCode;
	}

	public void setCamCode(String camCode) {
		this.camCode = camCode;
	}

	public String getIp() {
		return ip;
	}

	public void setIp(String ip) {
		this.ip = ip;
	}

	public String getLocationCode() {
		return locationCode;
	}

	public void setLocationCode(String locationCode) {
		this.locationCode = locationCode;
	}

	

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public LocationInfoModel getLocationInfo() {
		return locationInfo;
	}

	public void setLocationInfo(LocationInfoModel locationInfo) {
		this.locationInfo = locationInfo;
	}

	
	
	@Override
	public String toString() {
		return "CameraInfoModel [camCode=" + camCode + ", ip=" + ip + ", locationCode=" + locationCode + ", active="
				+ active + ", description=" + description + ", userId=" + userId + ", password=" + password
				+ ", locationInfo=" + locationInfo + "]";
	}
	
	
	
	
	
	
	
}
