package in.co.greenwave.controller;

import java.io.Serializable;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;

import in.co.greenwave.model.CameraInfoModel;
import in.co.greenwave.service.CameraInfoService;

@ManagedBean(name = "cameraBean")
@ViewScoped
public class CameraInfoController implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private List<CameraInfoModel> cameraInfo;
	private CameraInfoModel selectedCamera;
	//private CameraInfoModel camera = new CameraInfoModel();
	private boolean editMode = false;
	private String originalCamCode;
	private CameraInfoModel editingRow;
	private CameraInfoModel cameraModel;
	private CameraInfoService cameraService = new CameraInfoService();
	



	

	public boolean isEditMode() {
		return editMode;
	}

	public void setEditMode(boolean editMode) {
		this.editMode = editMode;
	}

	public void prepareEdit(CameraInfoModel camera) {
		this.selectedCamera = camera;
		
		System.out.println("EDIT clicked: " + camera.getCamCode()); // debug
	}

	public void edit(CameraInfoModel cam) {

	    this.cameraModel = cam;   // THIS must match XHTML
	    this.originalCamCode = cam.getCamCode();
	    this.editMode = true;
	    this.editingRow = cam;
	}
	

	
	public void cancelEdit() {

	    cameraModel = new CameraInfoModel();
	    editMode = false;
	    editingRow = null;
	}
	
	
	public void saveOrUpdate() {

	    if(editMode) {

	        cameraService.updateCameraInfo(cameraModel);

	        FacesContext.getCurrentInstance()
	        .addMessage(null,new FacesMessage("Camera Updated"));

	    } else {

	        cameraService.saveCameraInfo(cameraModel);

	        FacesContext.getCurrentInstance()
	        .addMessage(null,new FacesMessage("Camera Saved"));
	    }

	    cameraInfo = cameraService.getCameraInfo();

	    cameraModel = new CameraInfoModel();
	    editMode = false;
	}

	@PostConstruct()
	private void init() {
		cameraModel = new CameraInfoModel();
		cameraInfo = cameraService.getCameraInfo();
		
	}

	
	public void prepareDelete(CameraInfoModel cam) {
	    this.selectedCamera = cam;
	}
	public void saveCameraInfo() {

	    try {

	        // Save to database
	        cameraService.saveCameraInfo(cameraModel);

	        // Refresh table list
	        cameraInfo = cameraService.getCameraInfo();

	        // Show success message
	        FacesContext.getCurrentInstance().addMessage(null,
	            new FacesMessage(FacesMessage.SEVERITY_INFO,
	                    "Success",
	                    "Camera saved successfully."));

	        // Clear form
	        cameraModel = new CameraInfoModel();

	    } catch (Exception e) {

	        e.printStackTrace();

	        // Show error message
	        FacesContext.getCurrentInstance().addMessage(null,
	            new FacesMessage(FacesMessage.SEVERITY_ERROR,
	                    "Error",
	                    "Failed to save camera. Please try again."));
	    }
	}


	public void deleteCamera(String camCode) {
		cameraService.deleteCameraInfo(camCode); // call DAO
		cameraInfo = cameraService.getCameraInfo();// reload list
	}

	public void updateCamera() {
		cameraService.updateCameraInfo(selectedCamera);
		System.out.println("update camera info");
		// reload list after update
		cameraInfo = cameraService.getCameraInfo();
	}


	
	
	
	
	public CameraInfoModel getCameraModel() {
		return cameraModel;
	}

	public CameraInfoModel getSelectedCamera() {
		return selectedCamera;
	}

	public void setSelectedCamera(CameraInfoModel selectedCamera) {
		this.selectedCamera = selectedCamera;
	}

	public void setCameraModel(CameraInfoModel cameraModel) {
		this.cameraModel = cameraModel;
	}

	public CameraInfoService getCameraService() {
		return cameraService;
	}

	public void setCameraService(CameraInfoService cameraService) {
		this.cameraService = cameraService;
	}

	public List<CameraInfoModel> getCameraInfo() {
		return cameraInfo;
	}

	public void setCameraInfo(List<CameraInfoModel> cameraInfo) {
		this.cameraInfo = cameraInfo;
	}

}
