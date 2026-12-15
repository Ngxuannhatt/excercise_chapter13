package murach.data;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

@WebListener
public class DemoDatabaseInitializer implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent event) {
        if (!"true".equalsIgnoreCase(System.getenv("INIT_DEMO_DB"))) {
            return;
        }
        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS public.users ("
                    + "UserID INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY, "
                    + "Email VARCHAR(100) NOT NULL UNIQUE, "
                    + "FirstName VARCHAR(50) NOT NULL, LastName VARCHAR(50) NOT NULL)");
            statement.executeUpdate("INSERT INTO public.users (Email, FirstName, LastName) VALUES "
                    + "('jsmith@gmail.com', 'John', 'Smith'), "
                    + "('andi@murach.com', 'Andrea', 'Steelman'), "
                    + "('joelmurach@yahoo.com', 'Joel', 'Murach') ON CONFLICT (Email) DO NOTHING");
            event.getServletContext().log("Demo database initialized.");
        } catch (SQLException e) {
            throw new IllegalStateException("Could not initialize demo database.", e);
        }
    }
}
