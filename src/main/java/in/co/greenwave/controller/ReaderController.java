package in.co.greenwave.controller;


import in.co.greenwave.model.ReaderConfigModel;
import in.co.greenwave.service.ReaderConfigService;

import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;

import org.primefaces.event.RowEditEvent;

import java.io.Serializable;
import java.util.List;

@ManagedBean(name = "readerBean")
@ViewScoped
public class ReaderController  implements Serializable{

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private List<ReaderConfigModel> readerList;

    private ReaderConfigService service = new ReaderConfigService();

   
    private ReaderConfigModel newReader;
    private ReaderConfigModel selectedReader;

    public ReaderConfigModel getNewReader() {
    	 if(newReader == null){
    	        newReader = new ReaderConfigModel();
    	    }

    	    return newReader;
    }

    public void setNewReader(ReaderConfigModel newReader) {
        this.newReader = newReader;
    }
  
    public void setReaderList(List<ReaderConfigModel> readerList) {
        this.readerList = readerList;
    }
    
    @PostConstruct
    public void init(){

        readerList = service.getAllReaders();
        if(newReader == null){
            newReader = new ReaderConfigModel();
        }

        if(selectedReader == null){
            selectedReader = new ReaderConfigModel();
        }
    }

    public List<ReaderConfigModel> getReaderList() {
        return readerList;
    }

    public void addReader(){
        newReader = new ReaderConfigModel();
    }

    public void onRowEdit(RowEditEvent<ReaderConfigModel> event){

    	ReaderConfigModel r = event.getObject();

        if(r.getReaderID()==0){
            service.insertReader(r);
        }
        else{
            service.updateReader(r);
        }

    }

    public void deleteReader(ReaderConfigModel r){
System.out.println("deletel butoon on clcik");
System.out.println("delete"+r);
        service.deleteReader(r.getReaderID());

        readerList.remove(r);

    }
    
    public void onRowCancel(RowEditEvent<ReaderConfigModel> event){
    	 readerList = service.getAllReaders();
        System.out.println("Edit Cancelled");

    }
    
    public void saveReader(){

        System.out.println("SAVE METHOD CALLED");

        System.out.println("Reader Name: " + newReader);
        System.out.println("Reader IP: " + newReader.getReaderIP());

        service.insertReader(newReader);

        readerList = service.getAllReaders();

        newReader = new ReaderConfigModel();
    }

    public ReaderConfigModel getSelectedReader() {
        return selectedReader;
    }
    

  

    public void editReader(ReaderConfigModel r){

        this.selectedReader = r;

    }
    
    public void setSelectedReader(ReaderConfigModel selectedReader) {
        this.selectedReader = selectedReader;
    }
    
    public void updateReader(){
        System.out.println("UPDATE METHOD CALLED");
        System.out.println("Updated Name: " + selectedReader.getReaderName());
        System.out.println("Updated IP: " + selectedReader.getReaderIP());
        System.out.println("Updated Location: " + selectedReader.getReaderLocation());
        service.updateReader(selectedReader);
        System.out.println("selected reader"+selectedReader);
        
        System.out.println("selectedReader"+selectedReader.getMacAddress());
        readerList = service.getAllReaders();
    }
}