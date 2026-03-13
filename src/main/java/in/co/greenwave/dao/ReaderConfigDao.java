package in.co.greenwave.dao;


import in.co.greenwave.model.ReaderConfigModel;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ReaderConfigDao {

    public List<ReaderConfigModel> getAllReaders() {

        List<ReaderConfigModel> list = new ArrayList<>();

        try (Connection con = ConnectDB.getConnection()) {

            String sql = "SELECT * FROM RFID_Reader_Config";

            PreparedStatement ps = con.prepareStatement(sql);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                ReaderConfigModel r = new ReaderConfigModel();

                r.setReaderID(rs.getInt("ReaderID"));
                r.setReaderName(rs.getString("ReaderName"));
                r.setReaderModel(rs.getString("ReaderModel"));
                r.setReaderIP(rs.getString("ReaderIP"));
                r.setReaderPort(rs.getInt("ReaderPort"));
                r.setReaderLocation(rs.getString("ReaderLocation"));
                r.setReaderType(rs.getString("ReaderType"));
                r.setNoOfAntennas(rs.getInt("NoOfAntennas"));
                r.setTransmitPower(rs.getInt("TransmitPower"));
                r.setFirmwareVersion(rs.getString("FirmwareVersion"));
                r.setMacAddress(rs.getString("MacAddress"));
                r.setInstallationDate(rs.getDate("InstallationDate"));
                r.setStatus(rs.getInt("Status"));

                list.add(r);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }
    public void insertReader(ReaderConfigModel r){

        try(Connection con = ConnectDB.getConnection()){

            String sql = "INSERT INTO RFID_Reader_Config "
                    + "(ReaderName,ReaderModel,ReaderIP,ReaderPort,"
                    + "ReaderLocation,ReaderType,NoOfAntennas,"
                    + "TransmitPower,FirmwareVersion,MacAddress,"
                    + "InstallationDate,Status)"
                    + "VALUES(?,?,?,?,?,?,?,?,?,?,?,?)";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1,r.getReaderName());
            ps.setString(2,r.getReaderModel());
            ps.setString(3,r.getReaderIP());
            ps.setInt(4,r.getReaderPort());
            ps.setString(5,r.getReaderLocation());
            ps.setString(6,r.getReaderType());
            ps.setInt(7,r.getNoOfAntennas());
            ps.setInt(8,r.getTransmitPower());
            ps.setString(9,r.getFirmwareVersion());
            ps.setString(10,r.getMacAddress());
            ps.setDate(11,new java.sql.Date(r.getInstallationDate().getTime()));
            ps.setInt(12,r.getStatus());

            ps.executeUpdate();

        }catch(Exception e){
            e.printStackTrace();
        }

    }
    
    public void updateReader(ReaderConfigModel r){
    	System.out.println("Updating Reader ID: " + r.getReaderID());
    	System.out.println("Reader Name: " + r.getReaderName());
    	System.out.println("Reader IP: " + r.getReaderIP());
        try(Connection con = ConnectDB.getConnection()){

            String sql="UPDATE RFID_Reader_Config SET "
                    +"ReaderName=?,ReaderModel=?,ReaderIP=?,ReaderPort=?,"
                    +"ReaderLocation=?,ReaderType=?,NoOfAntennas=?,"
                    +"TransmitPower=?,FirmwareVersion=?,MacAddress=?,"
                    +"InstallationDate=?,Status=? WHERE ReaderIP=?";

            PreparedStatement ps=con.prepareStatement(sql);

            ps.setString(1,r.getReaderName());
            ps.setString(2,r.getReaderModel());
            ps.setString(3,r.getReaderIP());
            ps.setInt(4,r.getReaderPort());
            ps.setString(5,r.getReaderLocation());
            ps.setString(6,r.getReaderType());
            ps.setInt(7,r.getNoOfAntennas());
            ps.setInt(8,r.getTransmitPower());
            ps.setString(9,r.getFirmwareVersion());
            ps.setString(10,r.getMacAddress());

            if(r.getInstallationDate()!=null){
                ps.setDate(11,new java.sql.Date(r.getInstallationDate().getTime()));
            }else{
                ps.setNull(11,java.sql.Types.DATE);
            }

            ps.setInt(12,r.getStatus());
            ps.setString(13,r.getReaderIP());

            System.out.println("Updating ReaderID: "+r.getReaderID());

            int rows = ps.executeUpdate();
            System.out.println("Rows updated: "+rows);

        }catch(Exception e){
            e.printStackTrace();
        }

    }

	/*
	 * public void updateReader(ReaderConfigModel r){
	 * System.out.println("Updating Reader ID: " + r.getReaderID());
	 * System.out.println("Reader Name: " + r.getReaderName());
	 * System.out.println("Reader IP: " + r.getReaderIP()); try(Connection con =
	 * ConnectDB.getConnection()){
	 * 
	 * String sql="UPDATE RFID_Reader_Config SET "
	 * +"ReaderName=?,ReaderModel=?,ReaderIP=?,ReaderPort=?,"
	 * +"ReaderLocation=?,ReaderType=?,NoOfAntennas=?,"
	 * +"TransmitPower=?,FirmwareVersion=?,MacAddress=?,"
	 * +"InstallationDate=?,Status=? WHERE ReaderID=?";
	 * 
	 * PreparedStatement ps=con.prepareStatement(sql);
	 * 
	 * ps.setString(1,r.getReaderName()); ps.setString(2,r.getReaderModel());
	 * ps.setString(3,r.getReaderIP()); ps.setInt(4,r.getReaderPort());
	 * ps.setString(5,r.getReaderLocation()); ps.setString(6,r.getReaderType());
	 * ps.setInt(7,r.getNoOfAntennas()); ps.setInt(8,r.getTransmitPower());
	 * ps.setString(9,r.getFirmwareVersion()); ps.setString(10,r.getMacAddress());
	 * ps.setDate(11,new java.sql.Date(r.getInstallationDate().getTime()));
	 * ps.setInt(12,r.getStatus()); ps.setInt(13,r.getReaderID());
	 * 
	 * ps.executeUpdate(); System.out.println("Rows updated: " + ps);
	 * }catch(Exception e){ e.printStackTrace(); }
	 * 
	 * }
	 */
    public void deleteReader(String ip){

        try(Connection con = ConnectDB.getConnection()){

            String sql="DELETE FROM RFID_Reader_Config WHERE ReaderIP=?";

            PreparedStatement ps=con.prepareStatement(sql);

            ps.setString(1,ip);

            ps.executeUpdate();

        }catch(Exception e){
            e.printStackTrace();
        }

    }

		    
}
