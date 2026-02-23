package in.co.greenwave.controller;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import javax.faces.bean.ManagedBean;
import javax.faces.view.ViewScoped;

@ManagedBean(name = "dashboardBean")
@ViewScoped
public class DashboardBean implements Serializable {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	private int totalReaders = 24;
    private String readerHealth = "Good";
    private int todaysVehicles = 182;

    private List<ReaderInfo> readerList;

    public DashboardBean() {
        readerList = new ArrayList<>();
        readerList.add(new ReaderInfo("Reader 1", "Gate A", "Online"));
        readerList.add(new ReaderInfo("Reader 2", "Gate B", "Online"));
        readerList.add(new ReaderInfo("Reader 3", "Gate C", "Offline"));
        readerList.add(new ReaderInfo("Reader 4", "Gate D", "Offline"));
    }

    public void connect() {
        System.out.println("Connecting...");
    }

    
    public void disconnect() {
        System.out.println("Disconnecting...");
    }

    
    
    public void readTag() {
        System.out.println("Reading tag...");
    }

    public int getTotalReaders() { return totalReaders; }
    public String getReaderHealth() { return readerHealth; }
    public int getTodaysVehicles() { return todaysVehicles; }
    public List<ReaderInfo> getReaderList() { return readerList; }

   
    public static class ReaderInfo {
        private String name;
        private String location;
        private String status;

        public ReaderInfo(String name, String location, String status) {
            this.name = name;
            this.location = location;
            this.status = status;
        }

        public String getName() { return name; }
        public String getLocation() { return location; }
        public String getStatus() { return status; }
    }
}
