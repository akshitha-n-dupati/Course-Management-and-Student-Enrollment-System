package models;

/**
 * One student record (a row of the MySQL "students" table).
 * It lives in its own package so that students.jsp can import it.
 */
public class Student {
    private final int studentId;
    private final String name;
    private final String email;
    private final String department;
    private final int semester;

    public Student(int studentId, String name, String email, String department, int semester) {
        this.studentId = studentId;
        this.name = name;
        this.email = email;
        this.department = department;
        this.semester = semester;
    }

    public int getStudentId()     { return studentId; }
    public String getName()       { return name; }
    public String getEmail()      { return email; }
    public String getDepartment() { return department; }
    public int getSemester()      { return semester; }
}
