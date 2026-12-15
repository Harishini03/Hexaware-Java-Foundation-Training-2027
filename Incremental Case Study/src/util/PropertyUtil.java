package util;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class PropertyUtil {
    private static final String DEFAULT_PROPERTIES_FILE = "db.properties";

    private PropertyUtil() {
    }

    public static Properties loadProperties(String filePath) throws IOException {
        Properties props = new Properties();
        try (InputStream input = new FileInputStream(filePath)) {
            props.load(input);
            return props;
        } catch (IOException e) {
            try (InputStream cp = PropertyUtil.class.getClassLoader().getResourceAsStream(filePath)) {
                if (cp != null) {
                    props.load(cp);
                    return props;
                }
            }
            throw e;
        }
    }

    public static String getPropertyString() {
        return getPropertyString(DEFAULT_PROPERTIES_FILE);
    }

    public static String getPropertyString(String filePath) {
        try {
            Properties props = loadProperties(filePath);
            String host = props.getProperty("hostname", "localhost").trim();
            String port = props.getProperty("port", "3306").trim();
            String dbName = props.getProperty("dbname", props.getProperty("database", "WorkHubDB")).trim();
            String username = props.getProperty("username", "root").trim();
            String password = props.getProperty("password", "").trim();

            return String.format(
                    "jdbc:mysql://%s:%s/%s?user=%s&password=%s&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
                    host, port, dbName, username, password);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read database properties from " + filePath, e);
        }
    }
}
