package com.app.usermanagement.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "customers")
@PrimaryKeyJoinColumn(name = "user_id")
public class Customer extends User {

    @Column(name = "loyalty_points")
    private int loyaltyPoints = 0;

    public Customer() {
        super();
        this.setRole(UserRole.CUSTOMER);
    }

    public Customer(String name, String email, String phone, String address, String password) {
        super(name, email, phone, address, password, UserRole.CUSTOMER);
    }

    public int getLoyaltyPoints() { return loyaltyPoints; }
    public void setLoyaltyPoints(int loyaltyPoints) { this.loyaltyPoints = loyaltyPoints; }
}