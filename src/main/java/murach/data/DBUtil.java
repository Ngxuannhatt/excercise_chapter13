package murach.data;
import java.sql.*;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.HashMap;
import java.util.Map;
public class DBUtil {
    private static final EntityManagerFactory emf = createEntityManagerFactory();
    private static EntityManagerFactory createEntityManagerFactory() {
        String jdbcUrl = System.getenv("DB_URL");
        String dbUser = System.getenv("DB_USER");
        String dbPassword = System.getenv("DB_PASSWORD");

        // Trên Render, chuyển PostgreSQL URI sang JDBC URL.
        if (jdbcUrl == null || jdbcUrl.isBlank()) {
            String renderUrl = System.getenv("RENDER_DATABASE_URL");

            if (renderUrl != null && !renderUrl.isBlank()) {
                java.net.URI uri = java.net.URI.create(renderUrl.strip());

                if (uri.getHost() == null || uri.getPath() == null
                        || uri.getPath().length() < 2) {
                    throw new IllegalStateException(
                            "RENDER_DATABASE_URL không hợp lệ.");
                }

                int port = uri.getPort() == -1 ? 5432 : uri.getPort();

                jdbcUrl = "jdbc:postgresql://" + uri.getHost()
                        + ":" + port + uri.getPath()
                        + "?sslmode=require";
            }
        }

        if (jdbcUrl == null || jdbcUrl.isBlank()
                || dbUser == null || dbUser.isBlank()
                || dbPassword == null || dbPassword.isEmpty()) {
            throw new IllegalStateException(
                    "Thiếu cấu hình URL, DB_USER hoặc DB_PASSWORD.");
        }

        Map<String, Object> properties = new HashMap<>();
        properties.put("jakarta.persistence.jdbc.url", jdbcUrl.strip());
        properties.put("jakarta.persistence.jdbc.user", dbUser);
        properties.put("jakarta.persistence.jdbc.password", dbPassword);

        return Persistence.createEntityManagerFactory(
                "emailListPU", properties);
    }
    public static EntityManagerFactory getEmFactory() {
        return emf;
    }
    public static void closeStatement(Statement s) {
        try {
            if (s != null) {
                s.close();
            }
        } catch (SQLException e) {
            System.out.println(e);
        }
    }
    public static void closePreparedStatement(Statement ps) {
        try {
            if (ps != null) {
                ps.close();
            }
        } catch (SQLException e) {
            System.out.println(e);
        }
    }
    public static void closeResultSet(ResultSet rs) {
        try {
            if (rs != null) {
                rs.close();
            }
        } catch (SQLException e) {
            System.out.println(e);
        }
    }
}