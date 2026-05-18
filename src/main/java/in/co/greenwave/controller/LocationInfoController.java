package in.co.greenwave.controller;

import in.co.greenwave.dao.AuditLogDao;
import in.co.greenwave.model.LocationInfoModel;
import in.co.greenwave.service.LocationInfoService;
import in.co.greenwave.utility.SelectedLocation;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;

@ManagedBean(name = "locationBean")
@ViewScoped
public class LocationInfoController implements Serializable {

	private static final long serialVersionUID = 1L;
	private LocationInfoModel location;
	private List<LocationInfoModel> locations;
	private LocationInfoModel selectedLocation;
	private String selectedLocationCode;
	// private List<LocationInfoModel> selectedLocations;
	private List<SelectedLocation> selectedLocations;
	private int sequenceCounter = 1;
	private LocationInfoModel editingRow;
	private AuditLogDao auditDao = new AuditLogDao();
	
	
	private final LocationInfoService service = new LocationInfoService();

	@PostConstruct
	public void init() {
		System.out.println("Loacion Init method called");
		location = new LocationInfoModel();
		System.out.println("locationInfo is calling---------------------");
		// ZebraRFIDConnection.runTest();
		// TagRegisterDao.getData();
		selectedLocations = null;
		selectedLocations = new ArrayList<>();
		try {
			locations = service.findAllLocation();
			System.out.println("locationInfo is ending---------------------");
			System.out.println("Locations loaded: " + locations.size());
		} catch (Exception e) {
			locations = new ArrayList<>();
			e.printStackTrace();
		}
	}

	public void addLocation1() {
		System.out.println("adding location");
		if (selectedLocationCode != null && !selectedLocationCode.isEmpty()) {
			System.out.println(selectedLocationCode);
			LocationInfoModel selectedLoc = new LocationInfoModel();
			selectedLoc.setLocationCode(selectedLocationCode);
			/// selectedLoc.setLocation(selectedLocationCode);
			selectedLoc.setSequence(sequenceCounter++);
			// selectedLocations.add(selectedLoc);
			System.out.println(selectedLocationCode);
		}
	}

	public void addLocations() {
		System.out.println("add location method called--");
		if (selectedLocationCode == null || selectedLocationCode.trim().isEmpty()) {
			return;
		}

		if (selectedLocations.size() >= 8) {
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Limit Reached", "You can add maximum 8 locations only."));
			return;
		}

		long count = selectedLocations.stream().filter(l -> l.getLocationCode().equals(selectedLocationCode)).count();

		if (count >= 2) {
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Duplicate Limit", "Same location can be added only 3 times."));
			return;
		}

		SelectedLocation loc = new SelectedLocation();
		loc.setLocationCode(selectedLocationCode);
		loc.setSequence(selectedLocations.size() + 1);

		selectedLocations.add(loc);

		selectedLocationCode = null; // optional reset
	}

	/*
	 * public void saveLocation() {
	 * System.out.println("save method is calling---------------");
	 * service.saveLocationInfo(location); location = new LocationInfoModel();
	 * locations = service.findAllLocation();
	 * System.out.println("save methode is ending---------------"); }
	 */

	/*
	 * public void saveLocation() { try { System.out.println("save method Called");
	 * service.saveLocationInfo(location); // your DB insert
	 * service.findAllLocation(); // your DB insert
	 * FacesContext.getCurrentInstance().addMessage(null, new
	 * FacesMessage(FacesMessage.SEVERITY_INFO, "Success",
	 * "Location saved successfully!"));
	 * 
	 * } catch (Exception e) {
	 * 
	 * // Show SQL error in UI FacesContext.getCurrentInstance().addMessage(null,
	 * new FacesMessage(FacesMessage.SEVERITY_ERROR, "Save Failed",
	 * e.getMessage()));
	 * 
	 * // Prevent JSF from thinking everything is OK
	 * FacesContext.getCurrentInstance().validationFailed(); } }
	 */

	public void saveLocation() {
		try {
			System.out.println("save method Called");

			service.saveLocationInfo(location);

			// 🔥 THIS WAS MISSING
			locations = service.findAllLocation();

			// reset form
			location = new LocationInfoModel();

			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_INFO, "Success", "Location saved successfully!"));

		} catch (Exception e) {

			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Save Failed", e.getMessage()));

			FacesContext.getCurrentInstance().validationFailed();
		}
	}

	public void removeLocation(SelectedLocation loc) {
		System.out.println("🔥 removeLocation CALLED 🔥");

		if (loc == null) {
			System.out.println("loc is NULL");
			return;
		}

		System.out.println("Removing seq=" + loc.getSequence() + " code=" + loc.getLocationCode());

		selectedLocations.removeIf(x -> x.getSequence() == loc.getSequence());

		int i = 1;
		for (SelectedLocation l : selectedLocations) {
			l.setSequence(i++);
		}
	}

	// ==========================================================
	// STEP 2 : ACTUAL DELETE
	// ==========================================================
	// This method runs ONLY when user clicks YES
	// inside confirm dialog.
	//
	// Purpose:
	// 1. Check selected row is not null
	// 2. Delete row from database
	// 3. Reload updated table data
	// 4. Clear selectedLocation
	//
	// Flow:
	// Trash Click
//	      ↓
	// prepareDelete()
//	      ↓
	// Confirm Dialog Opens
//	      ↓
	// YES Click
//	      ↓
	// deleteLocation()
	// ==========================================================

	public void deleteLocation(LocationInfoModel loc) {

	    // Safety check
	    // Prevent NullPointerException
	    if (loc == null) {

	        System.out.println("Delete failed: selectedLocation is null");

	        return;
	    }

	    // Call service layer to delete from database
	    service.deleteLocation(loc);

	    // Reload latest data from database
	    // so UI table refreshes
	    locations = service.findAllLocation();

	    // Clear temporary selected object
	    selectedLocation = null;

	    System.out.println("Location deleted successfully");
	}
	public void clear() {
		this.location = new LocationInfoModel();
	}

	/*
	 * public void edit(LocationInfoModel path) {
	 * 
	 * this.selectedLocation = path; location = path; }
	 */
	public List<LocationInfoModel> getLocations() {
		return locations;
	}

	public void setLocations(List<LocationInfoModel> locations) {
		this.locations = locations;
	}

	public List<SelectedLocation> getSelectedLocations() {
		return selectedLocations;
	}

	public void setSelectedLocations(List<SelectedLocation> selectedLocations) {
		this.selectedLocations = selectedLocations;
	}

	public String getSelectedLocationCode() {
		return selectedLocationCode;
	}

	public void setSelectedLocationCode(String selectedLocationCode) {
		this.selectedLocationCode = selectedLocationCode;
	}

	public LocationInfoModel getLocation() {
		return location;
	}

	public void setLocation(LocationInfoModel location) {
		this.location = location;
	}

	public LocationInfoModel getSelectedLocation() {
		return selectedLocation;
	}

	public void setSelectedLocation(LocationInfoModel selectedLocation) {
		this.selectedLocation = selectedLocation;
	}

	public void addMessage(String summary, String detail) {
		FacesMessage message = new FacesMessage(FacesMessage.SEVERITY_INFO, summary, detail);
		FacesContext.getCurrentInstance().addMessage(null, message);
	}

	// add these fields
	private boolean editMode = false;
	private String originalLocationCode; // if code is PK and you allow editing, keep original

	public boolean isEditMode() {
		return editMode;
	}

	public LocationInfoModel getEditingRow() {
		return editingRow;
	}

	// Edit button calls this
	/*
	 * public void edit(LocationInfoModel row) { this.location = row; // bind form
	 * to the selected row this.editMode = true; this.originalLocationCode =
	 * row.getLocationCode(); // keep original if needed }
	 */

	public void edit(LocationInfoModel loc) {
		location = loc;
		originalLocationCode = loc.getLocationCode();
		editMode = true;
		editingRow = loc; // ⭐ Track editing row
	}

	// Cancel edit (optional)
	/*
	 * public void cancelEdit() { this.location = new LocationInfoModel();
	 * this.editMode = false; this.originalLocationCode = null; }
	 */
	public void cancelEdit() {
		location = new LocationInfoModel();
		editMode = false;
		editingRow = null; // remove highlight
	}

	// Save button calls this (one button handles both Add + Update)
	public void saveOrUpdate() {
		try {
			if (editMode) {
				// call your service update method
				// if locationCode is PK and editable, pass originalLocationCode too
				service.updateLocationInfo(location);
				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_INFO, "Updated", "Location updated successfully!"));
			} else {
				service.saveLocationInfo(location);
				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_INFO, "Saved", "Location saved successfully!"));
			}

			locations = service.findAllLocation(); // refresh table
			location = new LocationInfoModel(); // clear form
			editMode = false;
			originalLocationCode = null;

		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Failed", e.getMessage()));
			FacesContext.getCurrentInstance().validationFailed();
		}
	}
	// ==========================================================
	// STEP 1 : PREPARE DELETE
	// ==========================================================
	// This method DOES NOT delete anything from database.
	//
	// When user clicks trash icon:
//	      🗑️
	// this method runs first.
	//
	// Purpose:
	// 1. Store clicked row into selectedLocation
	// 2. Open confirm dialog
	//
	// Example:
	// User clicks delete on location WB_1
	// Then selectedLocation = WB_1
	//
	// After this dialog shows:
	// "Are you sure to delete WB_1 ?"
	// ==========================================================

	public void prepareDelete(LocationInfoModel loc) {

	    // Store selected row temporarily
	    this.selectedLocation = loc;

	    // Console log for debugging
	    System.out.println("Ready to delete: " + loc.getLocationCode());
	}
}
