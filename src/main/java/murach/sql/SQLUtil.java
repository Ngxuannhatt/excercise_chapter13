
package murach.sql;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;

public class SQLUtil {

    public static String getHtmlTable(ResultSet results)
            throws SQLException {

        StringBuilder htmlTable = new StringBuilder();

        ResultSetMetaData metaData =
                results.getMetaData();

        int columnCount =
                metaData.getColumnCount();

        htmlTable.append("<table>");

        // 1. Add header row
        htmlTable.append("<tr>");

        for (int i = 1; i <= columnCount; i++) {

            htmlTable.append("<th>");

            htmlTable.append(
                    escapeHtml(metaData.getColumnLabel(i)));

            htmlTable.append("</th>");
        }

        htmlTable.append("</tr>");

        // 2. Add data rows
        while (results.next()) {

            htmlTable.append("<tr>");

            for (int i = 1; i <= columnCount; i++) {

                htmlTable.append("<td>");

                htmlTable.append(
                        escapeHtml(results.getString(i)));

                htmlTable.append("</td>");
            }

            htmlTable.append("</tr>");
        }

        htmlTable.append("</table>");

        // 3. Return HTML table
        return htmlTable.toString();
    }

    // Prevent HTML injection / XSS
    public static String escapeHtml(String value) {

        if (value == null) {
            return "NULL";
        }

        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
