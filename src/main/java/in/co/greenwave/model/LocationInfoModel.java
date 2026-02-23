package in.co.greenwave.model;

import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;

import in.co.greenwave.dao.ConnectDB;

import java.io.Serializable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LocationInfoModel implements Serializable {
   
	private static final long serialVersionUID = 1L;

    // form fields
    private String locationCode;
    private String location;   
    private String ipAddress;
    private String readerNo;
    private int antenaNo;
    private String locationType;
    private int sequence;
    
    
    // table model
    private List<LocationInfoModel> locationList = new ArrayList<LocationInfoModel>();

    
    // when editing
    private LocationInfoModel selected;

    // actions
	/*
	 * public void save() { if (selected == null) { // add new LocationInfo li = new
	 * LocationInfo(); li.setLocationCode(locationCode); li.setLocation(location);
	 * li.setIpAddress(ipAddress); li.setReaderNo(readerNo);
	 * li.setantenaNo(antenaNo); li.setLocationType(locationType);
	 * locationList.add(li); FacesContext.getCurrentInstance().addMessage(null, new
	 * FacesMessage(FacesMessage.SEVERITY_INFO, "Saved", "Location added.")); } else
	 * { // update existing selected.setLocationCode(locationCode);
	 * selected.setLocation(location); selected.setIpAddress(ipAddress);
	 * selected.setReaderNo(readerNo); selected.setantenaNo(antenaNo);
	 * selected.setLocationType(locationType);
	 * FacesContext.getCurrentInstance().addMessage(null, new
	 * FacesMessage(FacesMessage.SEVERITY_INFO, "Updated", "Location updated.")); }
	 * clear(); // clear form (but keep table) }
	 */
    
	
    
	public LocationInfoModel() {
		// TODO Auto-generated constructor stub
	}

    public void clear() {
        locationCode = "";
        location = "";
        ipAddress = "";
        readerNo = null;
        antenaNo = 0;
        selected = null;
    }

    public void edit(LocationInfoModel li) {
        this.selected = li;
        this.locationCode = li.getLocationCode();
        this.location = li.getLocation();
        this.ipAddress = li.getIpAddress();
        this.readerNo = li.getReaderNo();
        this.antenaNo = li.getantenaNo();
        this.locationType = li.getLocationType();
    }

    public void delete(LocationInfoModel li) {
        locationList.remove(li);
        if (selected == li) selected = null;
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Deleted", "Location removed."));
    }
    
	

	public String getLocationCode() {
		return locationCode;
	}

	public void setLocationCode(String locationCode) {
		this.locationCode = locationCode;
	}

	public String getLocation() {
		return location;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	public String getIpAddress() {
		return ipAddress;
	}

	public void setIpAddress(String ipAddress) {
		this.ipAddress = ipAddress;
	}

	public String getReaderNo() {
		return readerNo;
	}

	public void setReaderNo(String i) {
		this.readerNo = i;
	}

	public int getantenaNo() {
		return antenaNo;
	}

	public void setantenaNo(int antenaNo) {
		this.antenaNo = antenaNo;
	}

	public String getLocationType() {
		return locationType;
	}

	public void setLocationType(String locationType) {
		this.locationType = locationType;
	}

	public List<LocationInfoModel> getLocationList() {
		return locationList;
	}

	public void setLocationList(List<LocationInfoModel> locationList) {
		this.locationList = locationList;
	}

	public LocationInfoModel getSelected() {
		return selected;
	}

	public void setSelected(LocationInfoModel selected) {
		this.selected = selected;
	}

	public static long getSerialversionuid() {
		return serialVersionUID;
	}


	public int getAntenaNo() {
		return antenaNo;
	}
	public void setAntenaNo(int antenaNo) {
		this.antenaNo = antenaNo;
	}
	public int getSequence() {
		return sequence;
	}
	public void setSequence(int sequence) {
		this.sequence = sequence;
	}

	
	@Override
	public String toString() {
		return "LocationInfoModel [locationCode=" + locationCode + ", location=" + location + ", ipAddress=" + ipAddress
				+ ", readerNo=" + readerNo + ", antenaNo=" + antenaNo + ", locationType=" + locationType + ", sequence="
				+ sequence + ", locationList=" + locationList + ", selected=" + selected + "]";
	}
	

	
	
	




    
    
}
