package in.co.greenwave.service;


import in.co.greenwave.dao.ReaderConfigDao;
import in.co.greenwave.model.ReaderConfigModel;
import java.util.List;

public class ReaderConfigService {

    private ReaderConfigDao dao = new ReaderConfigDao();

    public List<ReaderConfigModel> getReaders() {
        return dao.getAllReaders();
    }
    public List<ReaderConfigModel> getAllReaders(){
        return dao.getAllReaders();
    }

    public void insertReader(ReaderConfigModel r){
        dao.insertReader(r);
    }

    public void updateReader(ReaderConfigModel r){
    	System.out.println("selectedReader in service"+r.getMacAddress());
        dao.updateReader(r);
    }

    public void deleteReader(String id){
        dao.deleteReader(id);
    }
}