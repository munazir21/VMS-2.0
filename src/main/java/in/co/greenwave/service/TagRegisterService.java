package in.co.greenwave.service;

import in.co.greenwave.dao.TagRegisterDao;

public class TagRegisterService {

    private TagRegisterDao tagdao = new TagRegisterDao();
	private boolean tagRegistered;

    public boolean registerTag(String rfidTag, String createdBy) {
        return tagdao.insertTag(rfidTag, createdBy);
    }

    public boolean isTagAlreadyRegistered(String rfidTag) {
        return tagdao.isTagAlreadyRegistered(rfidTag);
    }
    
 
    
    public String processTag(String rfidTag, String createdBy) {

        // check if already registered
        if (tagdao.isTagAlreadyRegistered(rfidTag)) {
            return "EXISTS";
        }

        // register tag
        boolean saved = tagdao.insertTag(rfidTag, createdBy);

        if (saved) {
            return "REGISTERED";
        }

        return "ERROR";
    }

    public boolean isTagValid(String tag){
    	System.out.println("tagservice"+tag);
        return tagdao.isTagExists(tag);
    }
    public boolean isTagRegistered(String tag) {
    	System.out.println("tag is registerd");
    	return tagRegistered = tagdao.isTagRegistered(tag);
    	
    }
}