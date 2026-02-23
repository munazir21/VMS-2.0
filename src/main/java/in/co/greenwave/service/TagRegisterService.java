package in.co.greenwave.service;

import java.util.List;

import in.co.greenwave.dao.TagRegisterDao;
import in.co.greenwave.model.CameraInfoModel;

public class TagRegisterService {

	private TagRegisterDao tagdao = new TagRegisterDao();

	public boolean registerCard(String Data, String tag) {
		// TagRegisterDao tagdao2 = tagdao;
		boolean tagAlreadyRegistered = tagdao.isTagAlreadyRegistered(Data, tag);
		return tagAlreadyRegistered;
	}

	public boolean registerTag(String rfidTag) {
		// TODO Auto-generated method stub
		return false;
	}
}
