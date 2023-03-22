package com.aern.customerservice.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "reward_details")
public class RewardEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "phone_number" , length = 10)
    private String phoneNumber;
    @Column(name = "amount" , columnDefinition = "DECIMAL(10,2)")
    private Double redeemAmount;
    @Column(name = "scratch_card_num", unique = true)
    private String scratchCardNum;
    @Column(name = "upi_id")
    private String upiId;
}
