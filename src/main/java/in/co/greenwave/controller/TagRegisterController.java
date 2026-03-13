package in.co.greenwave.controller;

import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;

import in.co.greenwave.service.TagRegisterService;
import in.co.greenwave.utility.ReaderManager;

import javax.faces.bean.ManagedProperty;
import java.io.Serializable;

@ManagedBean(name = "tagBean")
@ViewScoped
public class TagRegisterController implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	@ManagedProperty("#{readerManager}")
	private ReaderManager readerManager;

	
	private TagRegisterService tagRegisterService=new TagRegisterService();

	public void connectReader() {
		readerManager.connectReaderMamnager();
	}

	public void disconnectReader() {
		readerManager.disconnectReader();
	}

	public void startReading() {
		readerManager.startReading();
	}

	public void stopReading() {
		readerManager.stopReading();
	}

	// ===== REQUIRED SETTER =====
	public void setReaderManager(ReaderManager readerManager) {
		this.readerManager = readerManager;
	}

	// ===== OPTIONAL GETTERS (IF YOU WANT TO USE tagBean IN UI) =====

	public boolean isConnectEnabled() {
		return readerManager.isConnectEnabled();
	}

	public boolean isDisconnectEnabled() {
		return readerManager.isDisconnectEnabled();
	}

	public boolean isStartEnabled() {
		return readerManager.isStartEnabled();
	}

	public boolean isStopEnabled() {
		return readerManager.isStopEnabled();
	}
	
	
	public void insertTag() {

	    String rfidTag = readerManager.getLastTag();

	    if (rfidTag == null || rfidTag.isEmpty()) {
	        FacesContext.getCurrentInstance().addMessage(null,
	            new FacesMessage(
	                FacesMessage.SEVERITY_WARN,
	                "No Card",
	                "Please scan a card first"
	            )
	        );
	        return;
	    }

	    
	    String userName = (String) FacesContext.getCurrentInstance()
                .getExternalContext()
                .getSessionMap()
                .get("LOGGED_USER");


	    boolean inserted = tagRegisterService.registerTag(rfidTag, userName);

	    if (inserted) {
	        FacesContext.getCurrentInstance().addMessage(null,
	            new FacesMessage(
	                FacesMessage.SEVERITY_INFO,
	                "Success",
	                "Card registered successfully"
	            )
	        );
	    } else{
	        FacesContext.getCurrentInstance().addMessage(null,
	            new FacesMessage(
	                FacesMessage.SEVERITY_WARN,
	                "Already Registered",
	                "Card is already registered"
	            )
	        );
	    }
	}
	
	
	/*
	 * public void insertTag() {
	 * 
	 * String rfidTag = readerManager.getLastTag();
	 * 
	 * if (rfidTag == null || rfidTag.isEmpty()) {
	 * FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(
	 * FacesMessage.SEVERITY_WARN, "No Card", "Please scan a card first" ) );
	 * return; }
	 * 
	 * boolean inserted = tagRegisterService.registerTag(rfidTag);
	 * 
	 * if (inserted) { FacesContext.getCurrentInstance().addMessage(null, new
	 * FacesMessage( FacesMessage.SEVERITY_INFO, "Success",
	 * "Card registered successfully" ) ); } else {
	 * FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(
	 * FacesMessage.SEVERITY_WARN, "Already Registered",
	 * "Card is already registered" ) ); } }
	 */
	
}
