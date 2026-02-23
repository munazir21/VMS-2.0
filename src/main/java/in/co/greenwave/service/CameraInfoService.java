package in.co.greenwave.service;

import java.util.List;

import in.co.greenwave.dao.CameraInfoDAO;
import in.co.greenwave.model.CameraInfoModel;

public class CameraInfoService {

	
	
	private final CameraInfoDAO  cameraDao =new CameraInfoDAO();
	
	
	
	public List<CameraInfoModel>  getCameraInfo(){
      System.out.println("cameraDao.getCameraInfo();"+cameraDao.getCameraInfo());		
		return cameraDao.getCameraInfo();
	}
	
	
	public void saveCameraInfo(CameraInfoModel  cameraInfo) {
		System.out.println("cameraInfo  service--------------");
		cameraDao.saveCameraInfo(cameraInfo);
	}
	
	public void deleteCameraInfo(String  cameraInfo ) {
		System.out.println("cameraInfo  deleting--------------");
		cameraDao.deleteCameraInfo(cameraInfo);
	}
	
	public void updateCameraInfo(CameraInfoModel cameraInfo) {
		cameraDao.updateCameraInfo(cameraInfo);
	}
}
