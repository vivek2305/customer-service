package com.aern.customerservice.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Column;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;
import java.time.LocalDate;

@Setter
@Getter
public class BaseAuditEntity {

    @Column(name = "CREATED_AT" , nullable = false , updatable = false)
    private LocalDate createdAt;
    @Column(name = "UPDATED_AT" , nullable = false)
    private LocalDate updatedAt;
    @Column(name = "CRT_USR_ID" , nullable = false)
    private String createdUserId;
    @Column(name = "UPD_USR_ID" , nullable = false)
    private String updatedUserId;

    @PrePersist
    public void preInsert(){
        createdAt = LocalDate.now();
        updatedAt = LocalDate.now();
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDate.now();
    }
}
