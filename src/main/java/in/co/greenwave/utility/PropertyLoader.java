package in.co.greenwave.utility;

import java.io.InputStream;
import java.util.Properties;

public class PropertyLoader {
	private static Properties properties = new Properties();

    static {
        try {
            InputStream input = PropertyLoader.class
                    .getClassLoader()
                    .getResourceAsStream("dbCredentials.properties");

            if (input != null) {
                properties.load(input);
            } else {
                System.out.println("config.properties file NOT found!");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String get(String key) {
        return properties.getProperty(key);
    }

}
