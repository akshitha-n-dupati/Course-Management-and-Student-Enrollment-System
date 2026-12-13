<%@ page import="java.util.List" %>
<%@ page import="StudentsServlet.Student" %>
<%
    List<Student> students =
        (List<Student>) request.getAttribute("students");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Students - Course Management System</title>
    <link rel="stylesheet" href="style.css">
</head>
<body>
    <main style="max-width:1000px;margin:40px auto;padding:25px;background:white;border-radius:16px;">
        <h1>Student Management</h1>
        <p>Student records retrieved from MySQL.</p>
        <p><a href="dashboard.html">Back to Dashboard</a></p>

        <% if (students == null || students.isEmpty()) { %>
            <p>No student records found.</p>
        <% } else { %>
            <p>Total students: <strong><%= students.size() %></strong></p>
            <table style="width:100%;border-collapse:collapse;">
                <thead>
                    <tr>
                        <th>ID</th><th>Name</th><th>Email</th>
                        <th>Department</th><th>Semester</th>
                    </tr>
                </thead>
                <tbody>
                    <% for (Student s : students) { %>
                    <tr>
                        <td><%= s.getStudentId() %></td>
                        <td><%= s.getName() %></td>
                        <td><%= s.getEmail() %></td>
                        <td><%= s.getDepartment() == null ? "-" : s.getDepartment() %></td>
                        <td><%= s.getSemester() == 0 ? "-" : s.getSemester() %></td>
                    </tr>
                    <% } %>
                </tbody>
            </table>
        <% } %>
    </main>
</body>
</html>