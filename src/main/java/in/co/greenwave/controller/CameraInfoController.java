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

	public void prepareEdit(CameraInfoModel camera) {
		this.selectedCamera = camera;
	}

	private CameraInfoModel cameraModel;
	private CameraInfoService cameraService = new CameraInfoService();

	@PostConstruct()
	private void init() {
		cameraModel = new CameraInfoModel();
		cameraInfo = cameraService.getCameraInfo();
		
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
