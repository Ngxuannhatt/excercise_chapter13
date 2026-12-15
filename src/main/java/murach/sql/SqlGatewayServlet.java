
package murach.sql;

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
