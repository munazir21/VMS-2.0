package in.co.greenwave.model;

import java.util.List;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.Location;

import in.co.greenwave.dao.CredentialDao;

public class UserCredential {

	private CredentialDao LocationDao;
	
	 private List<Location> locations;
	    private Location location ;

	    private Location selectedForDelete;

	    // user credential fields
	    private String username;
	    private String password;

	    @PostConstruct
	    public void init() {
	        locations = LocationDao.getAllLocations();
	    }

	    public void prepareDelete(Location loc) {
	        this.selectedForDelete = loc;
	    }

	    public void verifyAndDelete() {
	        // DEMO CREDENTIALS — replace with your DB user validation
	        if ("admin".equals(username) && "1234".equals(password)) {
	            
	            LocationDao.deleteLocation(selectedForDelete);
	            locations.remove(selectedForDelete);

	            FacesContext.getCurrentInstance().addMessage(null,
	                new FacesMessage(FacesMessage.SEVERITY_INFO,
	                "Success", "Record deleted successfully"));

	        } else {
	            FacesContext.getCurrentInstance().addMessage(null,
	                new FacesMessage(FacesMessage.SEVERITY_ERROR,
	                "Invalid Credentials", "Username or Password Incorrect"));
	        }

	        username = "";
	        password = "";
	    }

	    // GETTERS & SETTERS
	    public Location getLocation() { return location; }
	    public void setLocation(Location location) { this.location = location; }
	    public List<Location> getLocations() { return locations; }

	    public String getUsername() { return username; }
	    public void setUsername(String username) { this.username = username; }
	    public String getPassword() { return password; }
	    public void setPassword(String password) { this.password = password; }
	
	
}
