package in.co.greenwave.service;

import java.util.List;

import in.co.greenwave.dao.CardAllocationDAO;
import in.co.greenwave.model.PlantModel;

public class CardAllocationService {

	private CardAllocationDAO cardAllocationDao;

	public List<PlantModel> getAllPlantCode() {
		cardAllocationDao = new CardAllocationDAO();
		List<PlantModel> allPlants = cardAllocationDao.findAllPlants();
		System.out.println(allPlants + "" + allPlants);
		return allPlants;
	}

}
