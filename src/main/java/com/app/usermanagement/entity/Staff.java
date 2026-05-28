package com.app.usermanagement.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "staff")
@PrimaryKeyJoinColumn(name = "user_id")
public class Staff extends User {

    @Enumerated(EnumType.STRING)
    @Column(name = "staff_role")
    private StaffRole staffRole;

    private String department;

    public Staff() {
        super();
    }

    public Staff(String name, String email, String phone, String address, String password, StaffRole staffRole, String department) {
        super(name, email, phone, address, password, UserRole.STAFF);
        this.staffRole = staffRole;
        this.department = department;
    }

    public StaffRole getStaffRole() { return staffRole; }
    public void setStaffRole(StaffRole staffRole) { this.staffRole = staffRole; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
}