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
import java.io.Serializable;

@Entity
@Table(name = "VENDOR_INFO" , schema = "transdb")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MerchantEntity extends BaseAuditEntity implements Serializable {
    @Id
    @Column(name = "VENDOR_ID" , unique = true)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long merchantId;
    @Column(name = "VENDOR_KEY" , length = 100)
    private String key;
    @Column(name = "VENDOR_NAME" , length = 100)
    private String merchantName;
    @Column(name = "VENDOR_CATEGORY" , length = 100)
    private String categoryName;
}
