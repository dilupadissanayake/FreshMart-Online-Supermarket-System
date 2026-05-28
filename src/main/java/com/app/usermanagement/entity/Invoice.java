package com.app.usermanagement.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;


/**
 * Entity representing the Invoice table in the database.
 * (Simplified for demonstration, using standard JPA annotations).
 */
@Entity
@Data
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Customer name: must be a non-empty String
    @NotBlank(message = "Customer name is required")
    @Pattern(regexp = "^[A-Za-z ]+$", message = "Customer name can only contain letters and spaces")
    private String customerName;

    // Order ID: must contain at least one letter (not purely numeric)
    @NotBlank(message = "Order ID is required")
    @Pattern(regexp = "^(?!\\d+$)[A-Za-z0-9 ]+$", message = "The Order ID is invalid. It must contain at least one letter.")
    private String orderId;


    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal amount;


    private LocalDate date;


    @Pattern(regexp = "Pending|Paid|Cancelled",
            message = "Status must be Pending, Paid, or Cancelled")
    private String status;

    public Invoice() {
    }

    public Invoice(Long id, String customerName, String orderId, BigDecimal amount, LocalDate date, String status) {
        this.id = id;
        this.customerName = customerName;
        this.orderId = orderId;
        this.amount = amount;
        this.date = date;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}


