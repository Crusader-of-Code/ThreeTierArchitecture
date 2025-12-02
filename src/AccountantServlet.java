import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.Properties;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class AccountantServlet extends HttpServlet {

    private Connection getDBConnection() throws IOException, SQLException, ClassNotFoundException {
        String propsPath = getServletContext().getRealPath("/WEB-INF/conf/accountant.properties");
        Properties props = new Properties();
        try (InputStream in = new FileInputStream(propsPath)) {
            props.load(in);
        }
        String url      = props.getProperty("MYSQL_DB_URL");
        String user     = props.getProperty("MYSQL_DB_USERNAME");
        String password = props.getProperty("MYSQL_DB_PASSWORD");
        String driver   = props.getProperty("MYSQL_DB_DRIVER");
        Class.forName(driver);
        return DriverManager.getConnection(url, user, password);
    }

    private String resultSetToHtmlTable(ResultSet rs) throws SQLException {
        StringBuilder sb = new StringBuilder();
        sb.append("<table>");
        ResultSetMetaData meta = rs.getMetaData();
        int cols = meta.getColumnCount();
        sb.append("<tr>");
        for (int i = 1; i <= cols; i++) {
            sb.append("<th>").append(meta.getColumnLabel(i)).append("</th>");
        }
        sb.append("</tr>");
        while (rs.next()) {
            sb.append("<tr>");
            for (int i = 1; i <= cols; i++) {
                String v = rs.getString(i);
                if (v == null) v = "NULL";
                sb.append("<td>").append(v).append("</td>");
            }
            sb.append("</tr>");
        }
        sb.append("</table>");
        return sb.toString();
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        String choice = request.getParameter("report");
        if (choice == null) choice = "1";

        String procName;
        switch (choice) {
            case "1": procName = "Get_The_Sum_Of_All_Parts_Weights"; break;
            case "2": procName = "Get_The_Maximum_Status_Of_All_Suppliers"; break;
            case "3": procName = "Get_The_Total_Number_Of_Shipments"; break;
            case "4": procName = "Get_The_Name_Of_The_Job_With_The_Most_Workers"; break;
            case "5": procName = "List_The_Name_And_Status_Of_All_Suppliers"; break;
            default:  procName = "Get_The_Sum_Of_All_Parts_Weights";
        }

        String message;
        try (Connection conn = getDBConnection();
             CallableStatement cs = conn.prepareCall("{call " + procName + "()}")) {

            boolean hasResult = cs.execute();
            if (hasResult) {
                try (ResultSet rs = cs.getResultSet()) {
                    message = resultSetToHtmlTable(rs);
                }
            } else {
                message = "<span>No result set returned.</span>";
            }
        } catch (SQLException | ClassNotFoundException e) {
            message = "<span style='color:#d63031;'><b>Error executing report:</b><br/>"
                    + e.getMessage() + "</span>";
        }

        request.setAttribute("message", message);
        request.getRequestDispatcher("accountantHome.jsp").forward(request, response);
    }
}