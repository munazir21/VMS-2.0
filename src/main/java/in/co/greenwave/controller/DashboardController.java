package in.co.greenwave.controller;


import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;

import in.co.greenwave.service.DashboardService;

@ManagedBean(name="dashboard")
@ViewScoped
public class DashboardController {

    private DashboardService service = new DashboardService();

    private int totalCards;
    private int engagedCards;
    private int freeCards;
    private int todayVehicles;
    private int completedVehicles;
    private int vehiclesInside;
    private int pendingVehicles;

    @PostConstruct
    public void init(){

        totalCards = service.getTotalCards();
        engagedCards = service.getEngagedCards();
        freeCards = service.getFreeCards();
        todayVehicles = service.getTodayVehicles();
        completedVehicles = service.getCompletedVehicles();
        vehiclesInside = service.getVehiclesInside();
        pendingVehicles = service.getPendingVehicles();
    }

    public int getTotalCards() { return totalCards; }

    public int getEngagedCards() { return engagedCards; }

    public int getFreeCards() { return freeCards; }

    public int getTodayVehicles() { return todayVehicles; }

    public int getCompletedVehicles() { return completedVehicles; }

    public int getVehiclesInside() { return vehiclesInside; }

    public int getPendingVehicles() { return pendingVehicles; }

}