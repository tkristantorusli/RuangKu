package com.mobappdev.ruangku;

public class UserModel {
    private String uid;
    private String name;
    private String studentId;
    private String email;
    private String role; // "Student" or "Librarian"

    // Required empty constructor for Firestore
    public UserModel() {}

    public UserModel(String uid, String name, String studentId, String email, String role) {
        this.uid = uid;
        this.name = name;
        this.studentId = studentId;
        this.email = email;
        this.role = role;
    }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}