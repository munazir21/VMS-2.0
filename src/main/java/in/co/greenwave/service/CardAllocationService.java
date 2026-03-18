package in.co.greenwave.service;

import java.util.List;

import in.co.greenwave.dao.CardAllocationDAO;
import in.co.greenwave.dao.PathInfoDAO;
import in.co.greenwave.dao.TagRegisterDao;
import in.co.greenwave.model.GateApiModel;
import in.co.greenwave.model.GateApiModel.MultiMaterialDetail;
import in.co.greenwave.model.PathInfoModel;
import in.co.greenwave.model.PlantModel;
import in.co.greenwave.model.VehicleDataModel;
import in.co.greenwave.utility.CardStatusModel;

public class CardAllocationService {

	private CardAllocationDAO cardAllocationDao;
 // private TagRegisterDao tagRegisterDao;
   private PathInfoDAO pathDao=new PathInfoDAO();
  private TagRegisterDao tagRegisterDao = new TagRegisterDao();
	public List<PlantModel> getAllPlantCode() {
		cardAllocationDao = new CardAllocationDAO();
		List<PlantModel> allPlants = cardAllocationDao.findAllPlants();
		System.out.println(allPlants + "" + allPlants);
		return allPlants;
	}

	

	public boolean allocateCard(GateApiModel apiResponse, String rfidTag, String pathCode, String unit,
			String plantCode, String user) {

		boolean saved = cardAllocationDao.insertTitoData(apiResponse, rfidTag, pathCode, unit, plantCode, user);

		if (saved) {
			tagRegisterDao.activateTag(rfidTag);
		}

		return saved;
	}
	
	public List<CardStatusModel> getCardStatus(String tag){

	    return cardAllocationDao.getCardStatus(tag);

	}
	
	public void saveMaterialDetails(String gateSlip, List<MultiMaterialDetail> materials) {
		cardAllocationDao.insertMaterialDetails(gateSlip, materials);

	}
	public boolean deallocateCard(String tag,String user,String etweight,String ltweight,String unit){

	    return cardAllocationDao.deallocateCard(tag,user, etweight, ltweight, unit);

	}
	
	public boolean isCardActive(String tag) {
		return cardAllocationDao.isCardActive(tag);
	}
	  public List<VehicleDataModel> getActiveVehicles() {

	        return cardAllocationDao.getActiveVehicles();
	    }

	    public List<CardStatusModel> getVehicleStatus(String vehicleNo, String gateSlipNo) {

	        return cardAllocationDao.getVehicleStatus(vehicleNo, gateSlipNo);
	    }
  
}
