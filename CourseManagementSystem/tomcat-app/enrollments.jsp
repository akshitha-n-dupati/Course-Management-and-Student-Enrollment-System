
<%@ page import="java.util.List" %>
<%
    List<String[]> enrollments =
        (List<String[]>) request.getAttribute("enrollments");

    Integer totalCredits =
        (Integer) request.getAttribute("totalCredits");

    if (enrollments == null) {
        enrollments = new java.util.ArrayList<>();
    }

    if (totalCredits == null) {
        totalCredits = 0;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Enrollments - Course Management System</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/style.css">
</head>
<body class="app-page">
    <header class="topbar">
        <div class="brand">
           <span class="brand-icon">CS</span>
            <span>Course Management <strong>System</strong></span>
        </div>
        <nav class="main-nav">
            <a href="dashboard.html">Dashboard</a>
            <a href="courses.html">Courses</a>
            <a href="enrollments">My Enrollments</a>
            <a href="login.html" class="logout-btn">Logout</a>
        </nav>
    </header>

    <main class="page-content">
        <section class="page-heading">
            <div>
                <p class="small-title">MY ACADEMIC RECORD</p>
                <h1>My Enrollments</h1>
                <p>View your enrolled courses and track your academic progress.</p>
            </div>
        </section>

        <section class="enrollment-summary">
            <div class="summary-card">
                <span class="summary-icon">C</span>
                <div>
                    <small>Enrolled Courses</small>
                    <strong><%= enrollments.size() %></strong>
                </div>
            </div>
            <div class="summary-card">
                <span class="summary-icon">CR</span>
                <div>
                    <small>Total Credits</small>
                    <strong><%= totalCredits %></strong>
                </div>
            </div>
            <div class="summary-card">
                <span class="summary-icon">OK</span>
                <div>
                    <small>Completed</small>
                    <strong>0</strong>
                </div>
            </div>
        </section>

        <section class="table-card">
            <div class="table-header">
                <div>
                    <h2>Enrolled Courses</h2>
                    <p>Your current course enrollments</p>
                </div>
                <a href="courses.html" class="secondary-button">Browse Courses</a>
            </div>

            <div class="table-container">
                <table>
                    <thead>
                        <tr>
                            <th>Course</th>
                            <th>Credits</th>
                            <th>Enrollment Date</th>
                            <th>Status</th>
                        </tr>
                    </thead>
                    <tbody>
                    <% if (enrollments.isEmpty()) { %>
                        <tr>
                            <td colspan="4">You have not enrolled in any courses yet.</td>
                        </tr>
                    <% } else {
                        for (String[] item : enrollments) { %>
                        <tr>
                           <td><strong><%= item[0] %></strong></td>
                            <td><%= item[1] %></td>
                            <td><%= item[2] %></td>
                            <td><span class="status active-status">Active</span></td>
                        </tr>
                    <%  }
                       } %>
                    </tbody>
                </table>
            </div>
        </section>
    </main>

    <footer class="app-footer">
        <span>© 2026 Course Management System</span>
        <span>Learn &nbsp;|&nbsp; Grow &nbsp;|&nbsp; Succeed</span>
    </footer>
</body>
</html>
