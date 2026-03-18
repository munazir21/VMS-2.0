package in.co.greenwave.service;


import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import in.co.greenwave.dao.DashboardDao;
import in.co.greenwave.model.CardStatusModel;
import in.co.greenwave.model.LocationVehicleDTO;
import in.co.greenwave.model.VehicleDataModel;

public class DashboardService {

    private DashboardDao dao = new DashboardDao();

    
    public List<LocationVehicleDTO> getLocationVehicleCount(){

        return dao.getLocationVehicleCount();

    }
    public int getTotalCards(){
        return dao.getTotalCards();
    }

    public int getEngagedCards(){
        return dao.getEngagedCards();
    }

    public int getFreeCards(){
        return dao.getFreeCards();
    }

    public int getTodayVehicles(){
        return dao.getTodayVehicles();
    }

    public int getCompletedVehicles(){
        return dao.getCompletedVehicles();
    }

    public int getVehiclesInside(){
        return dao.getVehiclesInside();
    }

    public int getPendingVehicles(){
        return dao.getPendingVehicles();
    }
    
    public List<VehicleDataModel> getActiveVehicles() {

        return dao.getActiveVehicles();
    }

    public List<CardStatusModel> getVehicleStatus(String vehicleNo, String gateSlipNo) {

        return dao.getVehicleStatus(vehicleNo, gateSlipNo);
    }
 
    
    public Map<String, Integer> getFixed7DaysData() {

        Map<String, Integer> dbData = dao.getVehicleCountLast7Days();

        Map<String, Integer> finalData = new LinkedHashMap<>();

        // 🔥 FIXED ORDER (ALWAYS SAME)
        String[] days = {"Mon","Tue","Wed","Thu","Fri","Sat","Sun"};

        for (String day : days) {
            finalData.put(day, dbData.getOrDefault(day, 0));
        }

        return finalData;
    }

 
    
    public List<String> getChartLabels() {
        return new ArrayList<>(getFixed7DaysData().keySet());
    }

    public List<Integer> getChartData() {
        return new ArrayList<>(getFixed7DaysData().values());
    }

} 