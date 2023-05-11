package com.aern.customerservice.entity;

import com.aern.customerservice.enums.Gender;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;

@Entity
@Table(name = "USER_INFO" , schema = "transdb")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerEntity extends BaseAuditEntity implements Serializable {
    @Id
    @Column(name = "CUS_ID" , unique = true)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long customerId;
    @Column(name = "FULL_NAME")
    private String fullName;
    @Column(name = "EMAIL" , unique = true)
    private String emailId;
    @Column(name = "PHN_NO" , unique = true , length = 10)
    private String phoneNumber;
    @Column(name = "DOB" , length = 12)
    private String dateOfBirth;
    @Column(name = "GENDER" , length = 10)
    @Enumerated(EnumType.STRING)
    private Gender gender;
    @Column(name = "OTP" , length = 4)
    private String otp;
    @Column(name = "referral_id" , unique = true)
    private String referralId;
    @Column(name = "device_id")
    private String deviceId;
    @Column(name = "upi_id")
    private String upiId;
}