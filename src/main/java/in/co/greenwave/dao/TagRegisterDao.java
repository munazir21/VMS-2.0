package in.co.greenwave.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.UUID;

public class TagRegisterDao {

    // 1️⃣ Check if RFID tag already exists
    public boolean isTagAlreadyRegistered(String tag) {

        boolean exists = false;

        try (Connection conn = ConnectDB.getConnection()) {

            String sql = "SELECT 1 FROM TagBank WHERE RFID_Tag = ?";

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, tag);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                exists = true;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return exists;
    }

    // 2️⃣ Generate RFID_Data like VMS3UC13X1HO
    public String generateRFIDData() {

        String prefix = "VMS";

        String random = UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 9)
                .toUpperCase();

        return prefix + random;
    }

    // 3️⃣ Insert Tag
    public boolean insertTag(String rfidTag, String registeredBy) {

        try (Connection con = ConnectDB.getConnection()) {

            // Check duplicate
            if (isTagAlreadyRegistered(rfidTag)) {
                return false;
            }

            String rfidData = generateRFIDData();

            String sql = "INSERT INTO TagBank "
                    + "(RFID_Data, RFID_Tag, Status, LastLocationCode, RegisteredBy, RegisteredTime) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, rfidData);
            ps.setString(2, rfidTag);
            ps.setInt(3, 0);
            ps.setString(4, " ");
            ps.setString(5, registeredBy);
            ps.setTimestamp(6, new java.sql.Timestamp(System.currentTimeMillis()));

            ps.executeUpdate();

            return true;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }
    
    public void activateTag(String rfidTag) {

        try (Connection con = ConnectDB.getConnection()) {

            String sql = "UPDATE TagBank SET Status = 1 WHERE RFID_Tag = ?";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, rfidTag);

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public boolean isTagExists(String tag){
System.out.println("is tag exist "+tag);
        boolean exists = false;

        try(Connection con = ConnectDB.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "SELECT 1 FROM TagBank WHERE RFID_Tag = ? AND status = 1")){

            ps.setString(1, tag);

            ResultSet rs = ps.executeQuery();

            if(rs.next()){
                exists = true;
            }

        }catch(Exception e){
            e.printStackTrace();
        }

        return exists;
    }
}