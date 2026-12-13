
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        if (email == null || password == null
                || email.trim().isEmpty()
                || password.isEmpty()) {

            response.sendRedirect(
                request.getContextPath() + "/login.html"
            );
            return;
        }

        String sql =
            "SELECT student_id, name, email " +
            "FROM students WHERE email = ? AND password = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email.trim());
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    HttpSession session = request.getSession(true);

                    session.setAttribute(
                        "studentId", rs.getInt("student_id")
                    );

                    session.setAttribute(
                        "studentName", rs.getString("name")
                    );

                    session.setAttribute(
                        "studentEmail", rs.getString("email")
                    );

                    response.sendRedirect(
                        request.getContextPath() + "/dashboard.html"
                    );

                } else {

                    response.sendRedirect(
                        request.getContextPath()
                        + "/login.html?error=invalid"
                    );
                }
            }

        } catch (Exception e) {

            getServletContext().log("Login failed", e);

            response.sendError(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Login failed. Please check the server and database."
            );
        }
    }
}
