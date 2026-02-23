package in.co.greenwave.model;

import java.util.Calendar;




public class TagInfoModel {
	
	public TagInfoModel(String tagID, String antID, String tagLoc, Calendar timestamp) {
		super();
		this.tagID = tagID;
		this.antID = antID;
		this.tagLoc = tagLoc;
		this.timestamp = timestamp;
	}
	private String tagID;
	private String antID;
	private String tagLoc;
	private Calendar timestamp;
	
	
	
	
	public String getTagID() {
		return tagID;
	}
	public void setTagID(String tagID) {
		this.tagID = tagID;
	}
	public String getAntID() {
		return antID;
	}
	public void setAntID(String antID) {
		this.antID = antID;
	}
	public String getTagLoc() {
		return tagLoc;
	}
	public void setTagLoc(String tagLoc) {
		this.tagLoc = tagLoc;
	}
	public Calendar getTimestamp() {
		return timestamp;
	}
	public void setTimestamp(Calendar timestamp) {
		this.timestamp = timestamp;
	}
	
	
	
}
