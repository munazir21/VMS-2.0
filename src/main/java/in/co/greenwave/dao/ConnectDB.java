package in.co.greenwave.dao;

import java.io.FileInputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.util.Properties;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

import com.microsoft.sqlserver.jdbc.SQLServerDataSource;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public class ConnectDB {

	private static String user = "";
	private static String password = "";
	private static String ip = "";
	private static String dbName = "";
	private static int portNumber = 1433;
	private static String readerIp = "";
	private static HikariDataSource dataSource;
	InputStream inStream ;
	private static Properties prop = new Properties();
	static {
		fetchDBCredentials();

		HikariConfig config = new HikariConfig();
		config.setDriverClassName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
		config.setJdbcUrl("jdbc:sqlserver://" + ip + ":" + portNumber + ";databaseName=" + dbName);
		config.setUsername(user);
		config.setPassword(password);

		config.setMaximumPoolSize(25);
		config.setMinimumIdle(2);
		config.setIdleTimeout(600000);
		config.setMaxLifetime(1800000);
		config.setConnectionTimeout(30000);

		dataSource = new HikariDataSource(config);
		System.out.println("✅ HikariCP Connection Pool Initialized");
	}

	private static void fetchDBCredentials() {
		try ( InputStream inStream =ConnectDB.class.getClassLoader().getResourceAsStream("dbCredentials.properties")) {

			if (inStream == null) {
				throw new RuntimeException("dbCredentials.properties NOT FOUND in classpath");
			}

			//Properties prop = new Properties();
			prop.load(inStream);

			
			 readerIp = prop.getProperty("rfid.reader.ip");
			//user = prop.getProperty("user");
			//password = prop.getProperty("password");
			ip = prop.getProperty("db.host");
			
			dbName = prop.getProperty("db.name");
			user = prop.getProperty("db.username");
			
			password = prop.getProperty("db.password");

			System.out.println("✅ DB credentials loaded: " + ip + " / " + dbName);
		} catch (Exception e) {
			throw new RuntimeException("❌ Failed to load database credentials", e);
		}
	}

	
	public static Connection getConnection() {
	    try {
	        System.out.println("Connecting to DB: " + ip + ":" + portNumber + "/" + dbName);
	        return dataSource.getConnection();
	    } catch (Exception e) {
	        e.printStackTrace();   // IMPORTANT
	        throw new RuntimeException("❌ Cannot get DB connection", e);
	    }
	}
	  public static String getReaderIp() {
		  readerIp = prop.getProperty("readerIp");
	  return readerIp;
	  }

}
