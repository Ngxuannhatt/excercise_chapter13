package murach.data;

import org.postgresql.Driver;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

public final class DBConnection {
    private DBConnection() { }

    public static Connection getConnection() throws SQLException {
        String url = System.getenv("DB_URL");
        String user = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");
        // Render provides a PostgreSQL URI; credentials stay in separate properties.
        if (url == null || url.isBlank()) {
            String renderUrl = System.getenv("RENDER_DATABASE_URL");
            if (renderUrl != null && !renderUrl.isBlank()) {
                try {
                    java.net.URI uri = new java.net.URI(renderUrl.strip());
                    if (!("postgres".equals(uri.getScheme()) || "postgresql".equals(uri.getScheme()))
                            || uri.getHost() == null || uri.getRawPath() == null || uri.getRawPath().length() < 2) {
                        throw new SQLException("Invalid Render database configuration.", "08001");
                    }
                    int port = uri.getPort() == -1 ? 5432 : uri.getPort();
                    url = "jdbc:postgresql://" + uri.getHost() + ":" + port + uri.getRawPath()
                            + "?sslmode=require";
                } catch (java.net.URISyntaxException e) {
                    throw new SQLException("Invalid Render database configuration.", "08001");
                }
            }
        }
        if (url == null || url.isBlank() || user == null || user.isBlank()
                || password == null || password.isEmpty()) {
            throw new SQLException("Database configuration is missing (DB_URL, DB_USER, DB_PASSWORD).", "08001");
        }
        // Smart Tomcat environment values may contain accidental leading/trailing whitespace.
        url = url.strip();
        // Do not allow credentials in a JDBC URL, including its query string.
        if (url.contains("@") || url.toLowerCase(java.util.Locale.ROOT).matches(".*[?&](user|password)=.*")) {
            throw new SQLException("Put database credentials in DB_USER and DB_PASSWORD, not DB_URL.", "08001");
        }
        Driver driver = new Driver();
        if (!driver.acceptsURL(url)) {
            throw new SQLException("Invalid PostgreSQL JDBC URL. Expected jdbc:postgresql://host:port/database.", "08001");
        }
        Properties properties = new Properties();
        properties.setProperty("user", user);
        properties.setProperty("password", password);
        properties.setProperty("connectTimeout", "10");
        Connection connection = driver.connect(url, properties);
        if (connection == null) throw new SQLException("PostgreSQL driver rejected the JDBC URL.", "08001");
        return connection;
    }
}
