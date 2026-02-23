package in.co.greenwave.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;


public class TagRegisterDao {

	ConnectDB conn = null;
	PreparedStatement prst = null;
	ResultSet rs = null;
	

	public boolean isTagAlreadyRegistered(String data, String tag) {

		boolean flag = false;

		Connection conn = null;
		PreparedStatement pstm = null;

		try {
			String sql = "select top 1 * from TagBank where RFID_Data = ? or RFID_Tag = ?";
			conn = ConnectDB.getConnection();
			pstm = conn.prepareStatement(sql);
			pstm.setString(1, data);
			pstm.setString(2, tag);

			ResultSet rs = pstm.executeQuery();
			while (rs.next()) {
				flag = true;
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				conn.close();
				pstm.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}

		return flag;
	}

	public boolean registerTag(String data, String tag) {
		boolean flag = true;

		Connection conn = null;
		PreparedStatement pstm = null;
		try {
			String sql = "INSERT INTO [dbo].[TagBank] ([RFID_Data] ,[RFID_Tag] ,[Status] ,[LastLocationCode]) VALUES (? ,? ,0 ,null)";
			conn = ConnectDB.getConnection();
			pstm = conn.prepareStatement(sql);
			pstm.setString(1, data);
			pstm.setString(2, tag);

			int r = pstm.executeUpdate();
			if (r > 0)
				flag = true;
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				conn.close();
				pstm.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}

		return flag;
	}

}
