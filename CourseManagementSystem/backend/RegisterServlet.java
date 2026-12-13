import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String department = request.getParameter("department");

        int semester = Integer.parseInt(
                request.getParameter("semester")
        );

        response.setContentType("text/html");

        PrintWriter out = response.getWriter();

        try {

            Connection con = DBConnection.getConnection();

            // Check whether email already exists
            String checkSql =
                    "SELECT student_id FROM students WHERE email=?";

            PreparedStatement check =
                    con.prepareStatement(checkSql);

            check.setString(1, email);

            ResultSet rs = check.executeQuery();

            if (rs.next()) {

                out.println("<h2>Email already registered!</h2>");
                out.println("<a href='login.html'>Go to Login</a>");

                rs.close();
                check.close();
                con.close();

                return;
            }

            // Insert new student
            String sql =
                    "INSERT INTO students " +
                    "(name, email, password, department, semester) " +
                    "VALUES (?, ?, ?, ?, ?)";

            PreparedStatement ps =
                    con.prepareStatement(sql);

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, password);
            ps.setString(4, department);
            ps.setInt(5, semester);

            ps.executeUpdate();

            rs.close();
            check.close();
            ps.close();
            con.close();

            // Registration successful → Login page
            response.sendRedirect(
                request.getContextPath() + "/login.html"
            );

        } catch (Exception e) {

            e.printStackTrace();

            out.println("<h2>Registration Failed</h2>");
            out.println("<p>" + e.getMessage() + "</p>");
            out.println("<a href='register.html'>Try Again</a>");
        }
    }
}