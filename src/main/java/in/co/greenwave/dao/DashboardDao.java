
package in.co.greenwave.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import in.co.greenwave.dao.ConnectDB;

public class DashboardDao {

    public int getTotalCards() {

        int count = 0;

        try(Connection con = ConnectDB.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "SELECT COUNT(*) FROM TagBank")){

            ResultSet rs = ps.executeQuery();

            if(rs.next()){
                count = rs.getInt(1);
            }

        }catch(Exception e){
            e.printStackTrace();
        }

        return count;
    }


    public int getEngagedCards(){

        int count = 0;

        try(Connection con = ConnectDB.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "SELECT COUNT(*) FROM TITO_Data WHERE Active = 1")){

            ResultSet rs = ps.executeQuery();

            if(rs.next()){
                count = rs.getInt(1);
            }

        }catch(Exception e){
            e.printStackTrace();
        }

        return count;
    }


    public int getFreeCards(){

        int count = 0;

        try(Connection con = ConnectDB.getConnection();
            PreparedStatement ps = con.prepareStatement(

            "SELECT COUNT(*) FROM TagBank WHERE RFID_Tag NOT IN " +
            "(SELECT RFID_Tag FROM TITO_Data WHERE Active=1)")){

            ResultSet rs = ps.executeQuery();

            if(rs.next()){
                count = rs.getInt(1);
            }

        }catch(Exception e){
            e.printStackTrace();
        }

        return count;
    }


    public int getTodayVehicles(){

        int count = 0;

        try(Connection con = ConnectDB.getConnection();
            PreparedStatement ps = con.prepareStatement(

            "SELECT COUNT(*) FROM TITO_Data WHERE CAST(AssignTime AS DATE)=CAST(GETDATE() AS DATE)")){

            ResultSet rs = ps.executeQuery();

            if(rs.next()){
                count = rs.getInt(1);
            }

        }catch(Exception e){
            e.printStackTrace();
        }

        return count;
    }


    public int getCompletedVehicles(){

        int count = 0;

        try(Connection con = ConnectDB.getConnection();
            PreparedStatement ps = con.prepareStatement(

            "SELECT COUNT(*) FROM TITO_Data WHERE Active=0 AND CAST(AssignTime AS DATE)=CAST(GETDATE() AS DATE)")){

            ResultSet rs = ps.executeQuery();

            if(rs.next()){
                count = rs.getInt(1);
            }

        }catch(Exception e){
            e.printStackTrace();
        }

        return count;
    }


    public int getVehiclesInside(){

        int count = 0;

        try(Connection con = ConnectDB.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "SELECT COUNT(*) FROM TITO_Data WHERE Active=1")){

            ResultSet rs = ps.executeQuery();

            if(rs.next()){
                count = rs.getInt(1);
            }

        }catch(Exception e){
            e.printStackTrace();
        }

        return count;
    }


    public int getPendingVehicles(){

        int count = 0;

        try(Connection con = ConnectDB.getConnection();
            PreparedStatement ps = con.prepareStatement(

            "SELECT COUNT(*) FROM TITO_Data WHERE Active=1 AND OutWeight IS NULL")){

            ResultSet rs = ps.executeQuery();

            if(rs.next()){
                count = rs.getInt(1);
            }

        }catch(Exception e){
            e.printStackTrace();
        }

        return count;
    }
}
