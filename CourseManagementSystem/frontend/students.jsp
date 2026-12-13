<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="models.Student" %>
<%!
    // makes text safe to show inside HTML
    private static String h(String t) {
        if (t == null) return "";
        return t.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
%>
<%
    List<Student> students = (List<Student>) request.getAttribute("students");
%>
<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Students - Course Management System</title>

    <link rel="stylesheet" href="style.css">
</head>

<body class="dashboard-page">

    <!-- ================= NAVBAR ================= -->

    <header class="dashboard-topbar">

        <div class="dashboard-logo">
            <span class="logo-icon">🎓</span>
            <span>Course Management <b>System</b></span>
        </div>

        <div class="topbar-right">

            <div class="notification">
                🔔
                <span class="notification-count">3</span>
            </div>

            <div class="admin-profile">
                <div class="profile-circle">A</div>
                <span>Admin</span>
                <span class="dropdown-arrow">⌄</span>
            </div>

        </div>

    </header>


    <!-- ================= MAIN LAYOUT ================= -->

    <div class="dashboard-layout">

        <!-- ================= SIDEBAR ================= -->

        <aside class="sidebar">
            <nav class="sidebar-menu">

            <a href="dashboard.html" class="sidebar-item">
                <span class="menu-icon">▦</span>
                <span>Dashboard</span>
            </a>

            <a href="courses.html" class="sidebar-item">
                <span class="menu-icon">▤</span>
                <span>Courses</span>
            </a>

            <a href="subjects.html" class="sidebar-item">
                <span class="menu-icon">📚</span>
                <span>Subjects</span>
            </a>

            <a href="study-materials.html" class="sidebar-item">
                <span class="menu-icon">📖</span>
                <span>Study Materials</span>
            </a>

            <a href="students" class="sidebar-item active">
                <span class="menu-icon">♙</span>
                <span>Students</span>
            </a>

            <a href="enrollments.html" class="sidebar-item">
                <span class="menu-icon">▣</span>
                <span>My Enrollments</span>
            </a>

            <a href="binary-tree.html" class="sidebar-item">
                <span class="menu-icon">🌳</span>
                <span>Binary Tree</span>
            </a>

            <a href="binary-search-tree.html" class="sidebar-item">
                <span class="menu-icon">🔎</span>
                <span>Binary Search Tree</span>
            </a>

            <a href="course-graph.html" class="sidebar-item">
                <span class="menu-icon">🔗</span>
                <span>Course Graph</span>
            </a>

            <a href="search-courses.html" class="sidebar-item">
                <span class="menu-icon">🔍</span>
                <span>Search Courses</span>
            </a>

            <a href="sort-courses.html" class="sidebar-item">
                <span class="menu-icon">↕</span>
                <span>Sort Courses</span>
            </a>

            <a href="performance-comparison.html" class="sidebar-item">
                <span class="menu-icon">⏱</span>
                <span>Performance Comparison</span>
            </a>

            <a href="course-planner.html" class="sidebar-item">
                <span class="menu-icon">🎯</span>
                <span>Course Planner</span>
            </a>

            </nav>

            <div class="sidebar-divider"></div>

            <a href="login.html" class="sidebar-item logout-item">
                <span class="menu-icon">⇥</span>
                <span>Logout</span>
            </a>

            <div class="sidebar-bottom">
                <div class="graduation-art">🎓</div>
                <p>Better Learning</p>
                <strong>Brighter Future</strong>
                <div class="small-line"></div>
            </div>
        </aside>


        <!-- ================= CONTENT ================= -->

        <main class="dashboard-main">
            <h1 class="dsa-title">Students</h1>
            <p class="dsa-subtitle">Student records retrieved from the MySQL database.</p>

            <div class="dashboard-box dsa-section">
                <div class="box-heading"><h2>Student List</h2></div>
<% if (students == null || students.isEmpty()) { %>
                <p class="dsa-hint">No student records found.</p>
<% } else { %>
                <div class="dsa-stat">Total students: <%= students.size() %></div>
                <table class="dsa-table">
                    <thead><tr><th>ID</th><th>Name</th><th>Email</th><th>Department</th><th>Semester</th></tr></thead>
                    <tbody>
<% for (Student s : students) { %>
                        <tr>
                            <td><%= s.getStudentId() %></td>
                            <td><%= h(s.getName()) %></td>
                            <td><%= h(s.getEmail()) %></td>
                            <td><%= s.getDepartment() == null ? "-" : h(s.getDepartment()) %></td>
                            <td><%= s.getSemester() == 0 ? "-" : String.valueOf(s.getSemester()) %></td>
                        </tr>
<% } %>
                    </tbody>
                </table>
<% } %>
            </div>

        </main>

        </main>

    </div>


    <!-- ================= FOOTER ================= -->

    <footer class="dashboard-footer">
        <span>© 2026 Course Management System. All rights reserved.</span>
        <span>Learn&nbsp; | &nbsp;Grow&nbsp; | &nbsp;Succeed</span>
    </footer>

<script>

</script>
</body>

</html>
