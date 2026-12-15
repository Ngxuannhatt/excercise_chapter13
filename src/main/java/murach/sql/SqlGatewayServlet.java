
package murach.sql;

import murach.data.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;

@WebServlet("/sqlGateway")
public class SqlGatewayServlet extends HttpServlet {

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setAttribute(
                "sqlStatement", "SELECT * FROM users");

        request.getRequestDispatcher("/index.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        // 1. Get SQL statement from JSP
        String sqlStatement =
                request.getParameter("sqlStatement");

        String sqlResult = "";

        if (sqlStatement == null) {
            sqlStatement = "";
        }

        sqlStatement = sqlStatement.trim();

        // 2. Validate SQL statement
        if (sqlStatement.isEmpty()) {

            sqlResult =
                    "<p>Please enter an SQL statement.</p>";

        } else {

            // 3. Get connection and create statement
            try (Connection connection =
                         DBConnection.getConnection();

                 Statement statement =
                         connection.createStatement()) {

                statement.setQueryTimeout(10);
                statement.setMaxRows(1000);

                // 4. Execute SQL
                boolean hasResultSet =
                        statement.execute(sqlStatement);

                if (hasResultSet) {

                    // SELECT or other row-returning SQL
                    try (ResultSet resultSet =
                                 statement.getResultSet()) {

                        sqlResult =
                                SQLUtil.getHtmlTable(resultSet);
                    }

                } else {

                    // INSERT, UPDATE, DELETE or DDL
                    int rowCount =
                            statement.getUpdateCount();

                    sqlResult =
                            "<p>The statement executed successfully.";

                    if (rowCount >= 0) {

                        sqlResult += "<br>"
                                + rowCount
                                + " row(s) affected.";
                    }

                    sqlResult += "</p>";
                }

            } catch (SQLException e) {

                sqlResult =
                        "<p>Error executing the SQL statement:<br>"
                                + SQLUtil.escapeHtml(e.getSQLState() != null && (e.getSQLState().startsWith("08") || e.getSQLState().startsWith("28"))
                                ? "Database connection failed. Check DB_URL, credentials, network and TLS settings."
                                : e.getMessage())
                                + "</p>";
            }
        }

        // 5. Send result to JSP
        request.setAttribute(
                "sqlStatement", sqlStatement);

        request.setAttribute(
                "sqlResult", sqlResult);

        // 6. Forward to JSP
        request.getRequestDispatcher("/WEB-INF/index.jsp")
                .forward(request, response);
    }
}
