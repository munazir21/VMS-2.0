package in.co.greenwave.controller;


import java.io.Serializable;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;

import in.co.greenwave.model.CardStatusModel;
import in.co.greenwave.model.LocationVehicleDTO;
import in.co.greenwave.model.VehicleDataModel;
import in.co.greenwave.service.DashboardService;

@ManagedBean(name="dashboard")
@ViewScoped
public class DashboardController  implements Serializable{

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private DashboardService service = new DashboardService();

    private int totalCards;
    private int engagedCards;
    private int freeCards;
    private int todayVehicles;
    private int completedVehicles;
    private int vehiclesInside;
    private int pendingVehicles;
    private List<LocationVehicleDTO> locationVehicleList;
    private List<VehicleDataModel> vehicleList;
    private List<CardStatusModel> vehicleStatusList;
    private String selectedVehicleNo;
    private String selectedGateSlipNo;

    private List<String> chartLabels;
    private List<Integer> chartData;

    @PostConstruct
    public void init(){

        totalCards = service.getTotalCards();
        engagedCards = service.getEngagedCards();
        freeCards = service.getFreeCards();
        todayVehicles = service.getTodayVehicles();
        completedVehicles = service.getCompletedVehicles();
        vehiclesInside = service.getVehiclesInside();
        pendingVehicles = service.getPendingVehicles();
        locationVehicleList = service.getLocationVehicleCount();
        vehicleList = service.getActiveVehicles();
        chartLabels = service.getChartLabels();
        chartData = service.getChartData();
    }

    public void loadVehicleStatus(){

       
    	if(selectedVehicleNo != null && selectedVehicleNo.contains("|")) {

            String[] parts = selectedVehicleNo.split("\\|");

            selectedVehicleNo = parts[0];
            selectedGateSlipNo = parts[1];

            vehicleStatusList =
                service.getVehicleStatus(selectedVehicleNo, selectedGateSlipNo);
        }
    }

    public List<VehicleDataModel> getVehicleList() {
        return vehicleList;
    }

    public List<CardStatusModel> getVehicleStatusList() {
        return vehicleStatusList;
    }

    public String getSelectedVehicleNo() {
        return selectedVehicleNo;
    }

    public void setSelectedVehicleNo(String selectedVehicleNo) {
        this.selectedVehicleNo = selectedVehicleNo;
    }

    public String getSelectedGateSlipNo() {
        return selectedGateSlipNo;
    }

    public void setSelectedGateSlipNo(String selectedGateSlipNo) {
        this.selectedGateSlipNo = selectedGateSlipNo;
    }
    public int getTotalCards() { return totalCards; }

    public int getEngagedCards() { return engagedCards; }

    public int getFreeCards() { return freeCards; }

    public int getTodayVehicles() { return todayVehicles; }

    public int getCompletedVehicles() { return completedVehicles; }

    public int getVehiclesInside() { return vehiclesInside; }

    public int getPendingVehicles() { return pendingVehicles; }
    public List<LocationVehicleDTO> getLocationVehicleList() {
        return locationVehicleList;
    }

    public void setLocationVehicleList(List<LocationVehicleDTO> locationVehicleList) {
        this.locationVehicleList = locationVehicleList;
    }
    public List<String> getChartLabels() {
        return chartLabels;
    }

    public List<Integer> getChartData() {
        return chartData;
    }
	/*
	 * public List<CardStatusModel> getVehicleStatus() { return vehicleStatus; }
	 * 
	 * public void setVehicleStatus(List<CardStatusModel> vehicleStatus) {
	 * this.vehicleStatus = vehicleStatus; }
	 */
    
    

}