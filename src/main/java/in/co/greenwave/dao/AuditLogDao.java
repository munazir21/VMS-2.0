package in.co.greenwave.dao;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import in.co.greenwave.model.AuditLogModel;

public class AuditLogDao {
	ConnectDB conn = null;
	PreparedStatement prst = null;
	ResultSet rs = null;
	 public void saveAudit(AuditLogModel audit) {

	        try {

	            Connection con = ConnectDB.getConnection();

	            String sql = "INSERT INTO VMS_AUDIT_LOG "
	                    + "(MODULE_NAME, ACTION_TYPE, RECORD_ID, ACTION_BY, ACTION_TIME, OLD_DATA, NEW_DATA)"
	                    + " VALUES (?,?,?,?,GETDATE(),?,?)";

	            PreparedStatement ps = con.prepareStatement(sql);

	            ps.setString(1, audit.getModuleName());
	            ps.setString(2, audit.getActionType());
	            ps.setString(3, audit.getRecordId());
	            ps.setString(4, audit.getActionBy());
	            ps.setString(5, audit.getOldData());
	            ps.setString(6, audit.getNewData());

	            ps.executeUpdate();

	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }
}