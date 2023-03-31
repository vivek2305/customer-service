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
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "orders")
public class OrderEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long orderId;
    @Column(length = 36 , name = "purchase_txn_id" , unique = true)
    private String purchaseTxnId = UUID.randomUUID().toString();
    @Column(name = "amount" , columnDefinition = "DECIMAL(10,2)")
    private Long amount;
    @Column(name = "status")
    private String status;
    @Column(name = "purchased_value")
    private String value;
}
