package com.lifestyle.customer.Model;

import jakarta.persistence.*;
import java.time.LocalDateTime;


@Entity
@Table(name = "Customer")
public class Customer {

    @Id
    @Column(name = "custID")
    private Long custID;
    private String phone;
    private String email;
    @Column(name = "creationDate")
    private LocalDateTime creationDate;


    public Long getCustID() {
        return custID;
    }
    public void setCustID(Long custID) {
        this.custID = custID;
    }
    public String getPhone() {
        return phone;
    }
    public void setPhone(String phone) {
        this.phone = phone;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(LocalDateTime creationDate) {
        this.creationDate = creationDate;
    }
}