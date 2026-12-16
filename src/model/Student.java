package model;

// A student record kept by the Librarian (Figure 2: Student)
// Students do not log in: they transact at the library desk and the Librarian records everything.
public class Student {
    private String studentId;
    private String name;
    private String course;
    private String yearLevel;

    // Overloaded Constructor #1: default course and year level
    public Student(String studentId, String name) {
        this(studentId, name, "BSCS", "1");
    }

    // Overloaded Constructor #2: full student record
    public Student(String studentId, String name, String course, String yearLevel) {
        this.studentId = studentId;
        this.name = name;
        this.course = course;
        this.yearLevel = yearLevel;
    }

    public String getStudentId() { return studentId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }
    public String getYearLevel() { return yearLevel; }
    public void setYearLevel(String yearLevel) { this.yearLevel = yearLevel; }

    public String displayInfo() {
        return name + " (" + studentId + ") - " + course + " " + yearLevel;
    }

    // Shown in the "Student" drop-down of the Issue book window
    @Override
    public String toString() {
        return name + " (" + studentId + ")";
    }
}
