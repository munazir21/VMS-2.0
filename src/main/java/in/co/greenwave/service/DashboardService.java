package in.co.greenwave.service;


import in.co.greenwave.dao.DashboardDao;

public class DashboardService {

    private DashboardDao dao = new DashboardDao();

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
} 