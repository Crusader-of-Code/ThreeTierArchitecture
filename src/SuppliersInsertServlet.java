import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.Properties;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class SuppliersInsertServlet extends HttpServlet {

    private Connection getDBConnection() throws IOException, SQLException, ClassNotFoundException {
        String propsPath = getServletContext().getRealPath("/WEB-INF/conf/dataentry.properties");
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

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        String snum   = request.getParameter("snum");
        String sname  = request.getParameter("sname");
        String status = request.getParameter("status");
        String city   = request.getParameter("city");

        String message;

        String sql = "INSERT INTO suppliers (snum, sname, status, city) VALUES (?, ?, ?, ?)";

        try (Connection conn = getDBConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, snum);
            ps.setString(2, sname);
            ps.setInt(3, Integer.parseInt(status));
            ps.setString(4, city);

            int rows = ps.executeUpdate();
            message = "<span style='color:#00cec9;'>" + rows + " supplier record(s) inserted.</span>";

        } catch (SQLException | ClassNotFoundException | NumberFormatException e) {
            message = "<span style='color:#d63031;'><b>Error inserting supplier:</b><br/>"
                    + e.getMessage() + "</span>";
        }

        request.setAttribute("message", message);
        request.getRequestDispatcher("dataEntryHome.jsp").forward(request, response);
    }
}