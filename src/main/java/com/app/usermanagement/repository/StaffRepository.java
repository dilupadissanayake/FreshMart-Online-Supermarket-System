package com.app.usermanagement.repository;

import com.app.usermanagement.entity.Staff;
import com.app.usermanagement.entity.StaffRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StaffRepository extends JpaRepository<Staff, Long> {
    List<Staff> findByStaffRole(StaffRole staffRole);
}