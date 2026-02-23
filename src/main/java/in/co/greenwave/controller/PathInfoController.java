package in.co.greenwave.controller;

import in.co.greenwave.model.LocationInfoModel;
import in.co.greenwave.model.PathInfoModel;
import in.co.greenwave.service.PathInfoService;
import in.co.greenwave.utility.SelectedLocation;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;

@ManagedBean(name = "PathInfoBean")
@ViewScoped
public class PathInfoController implements Serializable {

	/**
	 * 
	 */

	// private List<PathInfoModel> pathInfo=new ArrayList<PathInfoModel>();

	private static final long serialVersionUID = 1L;
	// private final PathInfoDAO dao =PathInfoDAO;

	private final PathInfoService pathService = new PathInfoService();
	private List<PathInfoModel> pathInfo;
	private PathInfoModel pathInfoModel;
	// private LocationInfoController locationModelController;
	private List<SelectedLocation> selectedLocations;

	@ManagedProperty(value = "#{locationBean}")
	private LocationInfoController locationModelController;

	/*
	 * public void saveLocationInfo(PathInfoDAO loc) { dao.insertData(loc); }
	 */

	@PostConstruct
	private void init(){
		pathInfoModel = new PathInfoModel();
		pathInfo = pathService.findAllPathInfo();
		//System.out.println(" pathInfo for path controller " + pathInfo);
	}

	public PathInfoController() {
		super();
	}

	public void savePathInfo() {

		FacesContext context = FacesContext.getCurrentInstance();

		try {

			// 🔒 Minimum 4 locations REQUIRED
			if (locationModelController.getSelectedLocations() == null
					|| locationModelController.getSelectedLocations().size() < 4) {

				context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Insufficient Locations",
						"Please add at least 4 locations before saving."));
				return;
			}

			// collect locations
			List<String> selectedCodes = new ArrayList<>();
			for (SelectedLocation lm : locationModelController.getSelectedLocations()) {
				selectedCodes.add(lm.getLocationCode());
			}

			pathInfoModel.setLocationCode(selectedCodes);

			pathService.savePathInfo(pathInfoModel);
			pathInfo.add(pathInfoModel);

			pathInfoModel = new PathInfoModel();
			locationModelController.clear();
			//pathInfoModel = new PathInfoModel();
			  locationModelController.getSelectedLocations().clear();
			//selectedLocations=null;
			context.addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_INFO, "Success", "Path saved successfully."));

		} catch (Exception e) {

			e.printStackTrace();

			context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Unable to save Path."));
		}
	}

	public void removeLocation(SelectedLocation loc) {
		selectedLocations.remove(loc);

		// Re-sequence
		int i = 1;
		for (SelectedLocation l : selectedLocations) {
			l.setSequence(i++);
		}
	}

	public PathInfoModel getPathInfoModel() {
		return pathInfoModel;
	}

	public void setPathInfoModel(PathInfoModel pathInfoModel) {
		this.pathInfoModel = pathInfoModel;
	}

	public List<PathInfoModel> getPathInfo() {
		return pathInfo;
	}

	public void setPathInfo(List<PathInfoModel> pathInfo) {
		this.pathInfo = pathInfo;
	}

	public void clear() {
		this.pathInfoModel = new PathInfoModel();
	}

	public LocationInfoController getLocationModelController() {
		return locationModelController;
	}

	public void setLocationModelController(LocationInfoController locationModelController) {
		this.locationModelController = locationModelController;
	}

	public List<SelectedLocation> getSelectedLocations() {
		return selectedLocations;
	}

	public void setSelectedLocations(List<SelectedLocation> selectedLocations) {
		this.selectedLocations = selectedLocations;
	}

}
